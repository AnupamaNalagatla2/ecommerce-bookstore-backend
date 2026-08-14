package com.bookstore.service;

import com.bookstore.dto.CustomerRequest;
import com.bookstore.dto.CustomerResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.Customer;
import com.bookstore.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService unit tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer sampleCustomer;
    private CustomerRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleCustomer = new Customer("Alice Johnson", "alice@example.com",
                "+1-555-0101", "123 Maple St");
        sampleCustomer.setId(1L);

        sampleRequest = new CustomerRequest();
        sampleRequest.setName("Alice Johnson");
        sampleRequest.setEmail("alice@example.com");
        sampleRequest.setPhone("+1-555-0101");
        sampleRequest.setAddress("123 Maple St");
    }

    @Test
    @DisplayName("findAll returns mapped list of customer responses")
    void findAll_returnsMappedList() {
        when(customerRepository.findAll()).thenReturn(List.of(sampleCustomer));

        List<CustomerResponse> result = customerService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    @DisplayName("findById returns customer when found")
    void findById_returnsCustomer() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));

        CustomerResponse result = customerService.findById(1L);

        assertThat(result.getName()).isEqualTo("Alice Johnson");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when customer not found")
    void findById_throwsNotFoundException_whenNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create saves new customer when email is unique")
    void create_savesNewCustomer() {
        when(customerRepository.existsByEmail(anyString())).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenReturn(sampleCustomer);

        CustomerResponse result = customerService.create(sampleRequest);

        assertThat(result.getName()).isEqualTo("Alice Johnson");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    @DisplayName("create throws BadRequestException when email is already taken")
    void create_throwsBadRequest_whenEmailExists() {
        when(customerRepository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(sampleRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("alice@example.com");

        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("delete removes customer when found")
    void delete_removesCustomer() {
        when(customerRepository.existsById(1L)).thenReturn(true);

        customerService.delete(1L);

        verify(customerRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when not found")
    void delete_throwsNotFoundException_whenNotFound() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> customerService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
