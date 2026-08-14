package com.bookstore.service;

import com.bookstore.dto.BookRequest;
import com.bookstore.dto.BookResponse;
import com.bookstore.exception.BadRequestException;
import com.bookstore.exception.ResourceNotFoundException;
import com.bookstore.model.Book;
import com.bookstore.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookService unit tests")
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private Book sampleBook;
    private BookRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleBook = new Book("Clean Code", "Robert C. Martin", "978-0132350884",
                new BigDecimal("34.99"), 100, "Programming", "A great book.");
        sampleBook.setId(1L);

        sampleRequest = new BookRequest();
        sampleRequest.setTitle("Clean Code");
        sampleRequest.setAuthor("Robert C. Martin");
        sampleRequest.setIsbn("978-0132350884");
        sampleRequest.setPrice(new BigDecimal("34.99"));
        sampleRequest.setStockQuantity(100);
        sampleRequest.setCategory("Programming");
        sampleRequest.setDescription("A great book.");
    }

    @Test
    @DisplayName("findAll returns all books mapped to responses")
    void findAll_returnsAllBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));

        List<BookResponse> result = bookService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Clean Code");
        verify(bookRepository).findAll();
    }

    @Test
    @DisplayName("findById returns book when found")
    void findById_returnsBook_whenFound() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        BookResponse result = bookService.findById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getIsbn()).isEqualTo("978-0132350884");
    }

    @Test
    @DisplayName("findById throws ResourceNotFoundException when not found")
    void findById_throwsNotFoundException_whenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("create saves and returns new book")
    void create_savesAndReturnsBook() {
        when(bookRepository.existsByIsbn(anyString())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);

        BookResponse result = bookService.create(sampleRequest);

        assertThat(result.getTitle()).isEqualTo("Clean Code");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("create throws BadRequestException when ISBN already exists")
    void create_throwsBadRequestException_whenIsbnExists() {
        when(bookRepository.existsByIsbn("978-0132350884")).thenReturn(true);

        assertThatThrownBy(() -> bookService.create(sampleRequest))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("978-0132350884");

        verify(bookRepository, never()).save(any());
    }

    @Test
    @DisplayName("update updates fields and returns updated book")
    void update_updatesFieldsAndReturnsBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.findByIsbn(anyString())).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        sampleRequest.setTitle("Updated Title");
        BookResponse result = bookService.update(1L, sampleRequest);

        assertThat(result.getTitle()).isEqualTo("Updated Title");
    }

    @Test
    @DisplayName("delete removes book when it exists")
    void delete_removesBook_whenExists() {
        when(bookRepository.existsById(1L)).thenReturn(true);

        bookService.delete(1L);

        verify(bookRepository).deleteById(1L);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when book not found")
    void delete_throwsNotFoundException_whenNotFound() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(bookRepository, never()).deleteById(any());
    }
}
