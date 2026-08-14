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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CustomerService customerService;
    private final BookService bookService;

    public CartService(CartRepository cartRepository,
                       CustomerService customerService,
                       BookService bookService) {
        this.cartRepository = cartRepository;
        this.customerService = customerService;
        this.bookService = bookService;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(Long customerId) {
        Cart cart = getOrCreateCart(customerId);
        return CartResponse.from(cart);
    }

    public CartResponse addItem(Long customerId, CartItemRequest request) {
        Cart cart = getOrCreateCart(customerId);
        Book book = bookService.getBookOrThrow(request.getBookId());

        if (book.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException(
                    "Only " + book.getStockQuantity() + " copies of '" + book.getTitle() + "' available");
        }

        // If the book is already in the cart, increment quantity
        cart.getItems().stream()
                .filter(item -> item.getBook().getId().equals(book.getId()))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.setQuantity(item.getQuantity() + request.getQuantity()),
                        () -> cart.getItems().add(new CartItem(cart, book, request.getQuantity()))
                );

        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse updateItem(Long customerId, Long itemId, CartItemRequest request) {
        Cart cart = getCartOrThrow(customerId);
        CartItem item = getItemOrThrow(cart, itemId);

        Book book = item.getBook();
        if (book.getStockQuantity() < request.getQuantity()) {
            throw new BadRequestException(
                    "Only " + book.getStockQuantity() + " copies of '" + book.getTitle() + "' available");
        }

        item.setQuantity(request.getQuantity());
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse removeItem(Long customerId, Long itemId) {
        Cart cart = getCartOrThrow(customerId);
        CartItem item = getItemOrThrow(cart, itemId);
        cart.getItems().remove(item);
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse clearCart(Long customerId) {
        Cart cart = getCartOrThrow(customerId);
        cart.getItems().clear();
        return CartResponse.from(cartRepository.save(cart));
    }

    // --- Helpers ---

    private Cart getOrCreateCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    Customer customer = customerService.getCustomerOrThrow(customerId);
                    return cartRepository.save(new Cart(customer));
                });
    }

    private Cart getCartOrThrow(Long customerId) {
        // Ensure the customer exists first
        customerService.getCustomerOrThrow(customerId);
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart not found for customer id: " + customerId));
    }

    private CartItem getItemOrThrow(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", itemId));
    }
}
