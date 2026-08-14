package com.bookstore.service;

import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OrderResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.model.*;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService unit tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private Book book;
    private Cart cart;
    private OrderRequest orderRequest;

    @BeforeEach
    void setUp() {
        customer = new Customer("Alice", "alice@example.com", "+1-555-0101", "123 St");
        customer.setId(1L);

        book = new Book("Clean Code", "R. Martin", "978-0132350884",
                new BigDecimal("34.99"), 5, "Programming", "Desc");
        book.setId(2L);

        cart = new Cart(customer);
        cart.setId(10L);

        orderRequest = new OrderRequest();
        orderRequest.setCustomerId(1L);
        orderRequest.setShippingAddress("456 Oak Ave");
    }

    @Test
    @DisplayName("placeOrder creates order from cart, decrements stock, and clears cart")
    void placeOrder_createsOrder_decrementsStock_clearsCart() {
        CartItem item = new CartItem(cart, book, 2);
        cart.getItems().add(item);

        Order savedOrder = new Order(customer, "456 Oak Ave");
        savedOrder.setId(100L);
        savedOrder.getItems().add(new OrderItem(savedOrder, book, 2, book.getPrice()));
        savedOrder.recalculateTotal();

        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        OrderResponse result = orderService.placeOrder(orderRequest);

        assertThat(result.getStatus()).isEqualTo("PENDING");
        assertThat(book.getStockQuantity()).isEqualTo(3); // 5 - 2
        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    @DisplayName("placeOrder throws BadRequestException when cart is empty")
    void placeOrder_throwsBadRequest_whenCartEmpty() {
        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart)); // empty cart

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("empty");
    }

    @Test
    @DisplayName("placeOrder throws InsufficientStockException when book stock too low")
    void placeOrder_throwsInsufficientStock_whenStockTooLow() {
        CartItem item = new CartItem(cart, book, 10); // book only has 5
        cart.getItems().add(item);

        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> orderService.placeOrder(orderRequest))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessageContaining("Clean Code");
    }

    @Test
    @DisplayName("updateStatus updates order status to given value")
    void updateStatus_updatesOrderStatus() {
        Order order = new Order(customer, "456 Oak Ave");
        order.setId(1L);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse result = orderService.updateStatus(1L, "CONFIRMED");

        assertThat(result.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    @DisplayName("updateStatus throws BadRequestException for invalid status string")
    void updateStatus_throwsBadRequest_forInvalidStatus() {
        Order order = new Order(customer, "456 Oak Ave");
        order.setId(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateStatus(1L, "INVALID_STATUS"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("INVALID_STATUS");
    }
}
