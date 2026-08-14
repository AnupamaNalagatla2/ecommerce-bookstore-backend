package com.bookstore.config;

import com.bookstore.model.Book;
import com.bookstore.model.Customer;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(BookRepository bookRepository, CustomerRepository customerRepository) {
        return args -> {
            // Seed books
            bookRepository.save(new Book("Clean Code", "Robert C. Martin", "978-0132350884",
                    new BigDecimal("34.99"), 100, "Programming",
                    "A handbook of agile software craftsmanship."));
            bookRepository.save(new Book("The Pragmatic Programmer", "David Thomas, Andrew Hunt",
                    "978-0135957059", new BigDecimal("49.99"), 75, "Programming",
                    "Your journey to mastery."));
            bookRepository.save(new Book("Design Patterns", "Gang of Four", "978-0201633610",
                    new BigDecimal("54.99"), 50, "Software Architecture",
                    "Elements of reusable object-oriented software."));
            bookRepository.save(new Book("Effective Java", "Joshua Bloch", "978-0134685991",
                    new BigDecimal("44.99"), 80, "Programming",
                    "Best practices for the Java platform."));
            bookRepository.save(new Book("Spring in Action", "Craig Walls", "978-1617294945",
                    new BigDecimal("39.99"), 60, "Java / Spring",
                    "Covers Spring framework core and Spring Boot."));

            // Seed customers
            customerRepository.save(new Customer("Alice Johnson", "alice@example.com",
                    "+1-555-0101", "123 Maple St, Springfield, IL 62701"));
            customerRepository.save(new Customer("Bob Smith", "bob@example.com",
                    "+1-555-0102", "456 Oak Ave, Shelbyville, IL 62565"));
        };
    }
}
