package com.bookstore.dto;

import com.bookstore.model.Customer;

import java.time.LocalDateTime;

public class CustomerResponse {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CustomerResponse from(Customer customer) {
        CustomerResponse r = new CustomerResponse();
        r.id = customer.getId();
        r.name = customer.getName();
        r.email = customer.getEmail();
        r.phone = customer.getPhone();
        r.address = customer.getAddress();
        r.createdAt = customer.getCreatedAt();
        r.updatedAt = customer.getUpdatedAt();
        return r;
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
