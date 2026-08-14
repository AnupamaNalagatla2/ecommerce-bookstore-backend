package com.bookstore.dto;

import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private List<OrderItemResponse> items;
    private String status;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static OrderResponse from(Order order) {
        OrderResponse r = new OrderResponse();
        r.id = order.getId();
        r.customerId = order.getCustomer().getId();
        r.customerName = order.getCustomer().getName();
        r.items = order.getItems().stream().map(OrderItemResponse::from).toList();
        r.status = order.getStatus().name();
        r.totalAmount = order.getTotalAmount();
        r.shippingAddress = order.getShippingAddress();
        r.createdAt = order.getCreatedAt();
        r.updatedAt = order.getUpdatedAt();
        return r;
    }

    // Getters
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public List<OrderItemResponse> getItems() { return items; }
    public String getStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public static class OrderItemResponse {
        private Long id;
        private Long bookId;
        private String bookTitle;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;

        public static OrderItemResponse from(OrderItem item) {
            OrderItemResponse r = new OrderItemResponse();
            r.id = item.getId();
            r.bookId = item.getBook().getId();
            r.bookTitle = item.getBook().getTitle();
            r.quantity = item.getQuantity();
            r.unitPrice = item.getUnitPrice();
            r.subtotal = item.getSubtotal();
            return r;
        }

        // Getters
        public Long getId() { return id; }
        public Long getBookId() { return bookId; }
        public String getBookTitle() { return bookTitle; }
        public int getQuantity() { return quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getSubtotal() { return subtotal; }
    }
}
