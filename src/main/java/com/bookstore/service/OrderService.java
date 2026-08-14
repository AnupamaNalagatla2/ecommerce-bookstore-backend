package com.bookstore.service;

import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OrderResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.InsufficientStockException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.*;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final CartRepository cartRepository;

    public OrderService(OrderRepository orderRepository,
                        CustomerService customerService,
                        CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.cartRepository = cartRepository;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        return OrderResponse.from(getOrderOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findByCustomer(Long customerId) {
        customerService.getCustomerOrThrow(customerId); // validate customer exists
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream().map(OrderResponse::from).toList();
    }

    /**
     * Creates an order from the customer's current cart contents.
     * Validates stock, decrements inventory, and clears the cart.
     */
    public OrderResponse placeOrder(OrderRequest request) {
        Customer customer = customerService.getCustomerOrThrow(request.getCustomerId());

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseThrow(() -> new BadRequestException("Cart is empty — add books before placing an order"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty — add books before placing an order");
        }

        Order order = new Order(customer, request.getShippingAddress());

        for (CartItem cartItem : cart.getItems()) {
            Book book = cartItem.getBook();
            int qty = cartItem.getQuantity();

            if (book.getStockQuantity() < qty) {
                throw new InsufficientStockException(book.getTitle(), qty, book.getStockQuantity());
            }

            // Decrement stock
            book.setStockQuantity(book.getStockQuantity() - qty);

            // Snapshot price at the time of order
            order.getItems().add(new OrderItem(order, book, qty, book.getPrice()));
        }

        order.recalculateTotal();
        Order saved = orderRepository.save(order);

        // Clear cart after successful order
        cart.getItems().clear();
        cartRepository.save(cart);

        return OrderResponse.from(saved);
    }

    public OrderResponse updateStatus(Long id, String statusStr) {
        Order order = getOrderOrThrow(id);
        Order.Status newStatus;
        try {
            newStatus = Order.Status.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid order status: '" + statusStr + "'");
        }
        order.setStatus(newStatus);
        return OrderResponse.from(orderRepository.save(order));
    }

    private Order getOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }
}
