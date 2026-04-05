package com.library.service;

import com.library.dto.request.BookRequest;
import com.library.dto.response.BookResponse;
import com.library.entity.Book;
import com.library.exception.BookAlreadyExistsException;
import com.library.exception.BookCurrentlyBorrowedException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BookNotAvailableException;
import com.library.mapper.BookMapper;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookService Unit Tests")
class BookServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private BorrowRecordRepository borrowRecordRepository;
    @Mock private BookMapper bookMapper;

    @InjectMocks private BookService bookService;

    private Book sampleBook;
    private BookRequest sampleRequest;
    private BookResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .totalCopies(5)
                .availableCopies(5)
                .version(0L)
                .build();

        sampleRequest = BookRequest.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .totalCopies(5)
                .build();

        sampleResponse = BookResponse.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .totalCopies(5)
                .availableCopies(5)
                .version(0L)
                .build();
    }

    // ── addBook ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addBook: should save and return book response")
    void addBook_success() {
        when(bookRepository.existsByTitle(sampleRequest.getTitle())).thenReturn(false);
        when(bookMapper.toEntity(sampleRequest)).thenReturn(sampleBook);
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

        BookResponse result = bookService.addBook(sampleRequest);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Clean Code");
        assertThat(result.getTotalCopies()).isEqualTo(5);
        verify(bookRepository, times(1)).save(sampleBook);
    }

    @Test
    @DisplayName("addBook: should throw BookAlreadyExistsException when title exists")
    void addBook_duplicateTitle() {
        when(bookRepository.existsByTitle("Clean Code")).thenReturn(true);

        assertThatThrownBy(() -> bookService.addBook(sampleRequest))
                .isInstanceOf(BookAlreadyExistsException.class)
                .hasMessageContaining("Book with this name already exists");
    }

    // ── deleteBook ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteBook: should delete entire book when quantity is null")
    void deleteBook_fullSuccess() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(borrowRecordRepository.existsByBookAndReturnDateIsNull(sampleBook)).thenReturn(false);

        bookService.deleteBook(1L, null);

        verify(bookRepository, times(1)).delete(sampleBook);
    }

    @Test
    @DisplayName("deleteBook: should reduce inventory when quantity is provided")
    void deleteBook_partialSuccess() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        bookService.deleteBook(1L, 2);

        assertThat(sampleBook.getTotalCopies()).isEqualTo(3); // 5 - 2
        assertThat(sampleBook.getAvailableCopies()).isEqualTo(3);
        verify(bookRepository).save(sampleBook);
        verify(bookRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteBook: should throw BookNotAvailableException when removing more than available")
    void deleteBook_tooManyToRemove() {
        sampleBook.setAvailableCopies(1); // Only 1 available
        
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        assertThatThrownBy(() -> bookService.deleteBook(1L, 2))
                .isInstanceOf(BookNotAvailableException.class);
    }

    @Test
    @DisplayName("deleteBook: should throw BookNotFoundException when book does not exist")
    void deleteBook_bookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.deleteBook(99L, null))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("deleteBook: should throw BookCurrentlyBorrowedException when deleting book with active borrows")
    void deleteBook_currentlyBorrowed() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(borrowRecordRepository.existsByBookAndReturnDateIsNull(sampleBook)).thenReturn(true);

        assertThatThrownBy(() -> bookService.deleteBook(1L, null))
                .isInstanceOf(BookCurrentlyBorrowedException.class);

        verify(bookRepository, never()).delete(any());
    }

    // ── getAllBooks ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllBooks: should return simple book list")
    void getAllBooks_success() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));
        when(bookMapper.toResponse(sampleBook)).thenReturn(sampleResponse);

        List<BookResponse> result = bookService.getAllBooks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Clean Code");
    }
}
