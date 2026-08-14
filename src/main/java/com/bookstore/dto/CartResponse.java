package com.bookstore.dto;

import com.bookstore.model.Cart;
import com.bookstore.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {

    private Long id;
    private Long customerId;
    private List<CartItemResponse> items;
    private BigDecimal totalPrice;

    public static CartResponse from(Cart cart) {
        CartResponse r = new CartResponse();
        r.id = cart.getId();
        r.customerId = cart.getCustomer().getId();
        r.items = cart.getItems().stream().map(CartItemResponse::from).toList();
        r.totalPrice = cart.getTotalPrice();
        return r;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public List<CartItemResponse> getItems() { return items; }
    public BigDecimal getTotalPrice() { return totalPrice; }

    public static class CartItemResponse {
        private Long id;
        private Long bookId;
        private String bookTitle;
        private String author;
        private BigDecimal unitPrice;
        private int quantity;
        private BigDecimal subtotal;

        public static CartItemResponse from(CartItem item) {
            CartItemResponse r = new CartItemResponse();
            r.id = item.getId();
            r.bookId = item.getBook().getId();
            r.bookTitle = item.getBook().getTitle();
            r.author = item.getBook().getAuthor();
            r.unitPrice = item.getBook().getPrice();
            r.quantity = item.getQuantity();
            r.subtotal = item.getSubtotal();
            return r;
        }

        // Getters
        public Long getId() { return id; }
        public Long getBookId() { return bookId; }
        public String getBookTitle() { return bookTitle; }
        public String getAuthor() { return author; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public int getQuantity() { return quantity; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
