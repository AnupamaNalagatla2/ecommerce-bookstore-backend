package com.bookstore.service;

import com.bookstore.dto.CartItemRequest;
import com.bookstore.dto.CartResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.Book;
import com.bookstore.model.Cart;
import com.bookstore.model.CartItem;
import com.bookstore.model.Customer;
import com.bookstore.repository.CartRepository;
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
@DisplayName("CartService unit tests")
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private BookService bookService;

    @InjectMocks
    private CartService cartService;

    private Customer customer;
    private Book book;
    private Cart cart;

    @BeforeEach
    void setUp() {
        customer = new Customer("Alice", "alice@example.com", "+1-555-0101", "123 St");
        customer.setId(1L);

        book = new Book("Clean Code", "R. Martin", "978-0132350884",
                new BigDecimal("34.99"), 10, "Programming", "Desc");
        book.setId(2L);

        cart = new Cart(customer);
        cart.setId(10L);
    }

    @Test
    @DisplayName("getCart creates a new cart when none exists")
    void getCart_createsNewCart_whenNoneExists() {
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponse result = cartService.getCart(1L);

        assertThat(result.getCustomerId()).isEqualTo(1L);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    @DisplayName("addItem adds book to an empty cart")
    void addItem_addsBookToCart() {
        CartItemRequest request = new CartItemRequest();
        request.setBookId(2L);
        request.setQuantity(2);

        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(bookService.getBookOrThrow(2L)).thenReturn(book);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        CartResponse result = cartService.addItem(1L, request);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    @DisplayName("addItem throws BadRequestException when stock is insufficient")
    void addItem_throwsBadRequest_whenInsufficientStock() {
        CartItemRequest request = new CartItemRequest();
        request.setBookId(2L);
        request.setQuantity(100); // book has only 10

        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(bookService.getBookOrThrow(2L)).thenReturn(book);

        assertThatThrownBy(() -> cartService.addItem(1L, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("10");
    }

    @Test
    @DisplayName("removeItem removes the item from the cart")
    void removeItem_removesItemFromCart() {
        CartItem item = new CartItem(cart, book, 1);
        item.setId(100L);
        cart.getItems().add(item);

        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        cartService.removeItem(1L, 100L);

        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    @DisplayName("removeItem throws ResourceNotFoundException for unknown item")
    void removeItem_throwsNotFound_forUnknownItem() {
        when(customerService.getCustomerOrThrow(1L)).thenReturn(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));

        assertThatThrownBy(() -> cartService.removeItem(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
