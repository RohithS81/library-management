package com.library.service;

import com.library.dto.response.*;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.exception.*;
import com.library.mapper.BorrowRecordMapper;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BorrowService Unit Tests")
class BorrowServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private UserRepository userRepository;
    @Mock private BorrowRecordRepository borrowRecordRepository;
    @Mock private BorrowRecordMapper borrowRecordMapper;

    @InjectMocks private BorrowService borrowService;

    private Book availableBook;
    private Book outOfStockBook;
    private User user;
    private BorrowRecord activeBorrowRecord;
    private BorrowRecordResponse sampleResponse;

    @BeforeEach
    void setUp() {
        availableBook = Book.builder()
                .id(1L).title("Clean Code").author("Martin")
                .totalCopies(2).availableCopies(2).version(0L).build();

        outOfStockBook = Book.builder()
                .id(2L).title("Borrowed Book").author("Author")
                .totalCopies(1).availableCopies(0).version(1L).build();

        user = User.builder().id(10L).name("Alice").username("alice_client").build();

        activeBorrowRecord = BorrowRecord.builder()
                .id(100L).book(availableBook).user(user)
                .borrowDate(LocalDate.now().minusDays(3))
                .build();

        sampleResponse = BorrowRecordResponse.builder()
                .id(100L).bookId(1L).clientId(10L)
                .borrowDate(LocalDate.now()).build();
    }

    // ── borrowBook ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("borrowBook: success — decrements available copies and creates record")
    void borrowBook_success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(availableBook));
        when(userRepository.findByUsername("alice_client")).thenReturn(Optional.of(user));
        when(borrowRecordRepository.existsByBookAndUserAndReturnDateIsNull(availableBook, user)).thenReturn(false);
        when(bookRepository.saveAndFlush(availableBook)).thenReturn(availableBook);
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenReturn(activeBorrowRecord);
        when(borrowRecordMapper.toResponse(activeBorrowRecord)).thenReturn(sampleResponse);

        BorrowRecordResponse result = borrowService.borrowBook(1L, "alice_client");

        assertThat(result).isNotNull();
        assertThat(availableBook.getAvailableCopies()).isEqualTo(1); // 2 -> 1

        ArgumentCaptor<BorrowRecord> captor = ArgumentCaptor.forClass(BorrowRecord.class);
        verify(borrowRecordRepository).save(captor.capture());
        assertThat(captor.getValue().getBorrowDate()).isEqualTo(LocalDate.now());
        assertThat(captor.getValue().getReturnDate()).isNull();
    }

    @Test
    @DisplayName("borrowBook: should throw BookNotAvailableException when user already has an active borrow")
    void borrowBook_alreadyHasCopy() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(availableBook));
        when(userRepository.findByUsername("alice_client")).thenReturn(Optional.of(user));
        when(borrowRecordRepository.existsByBookAndUserAndReturnDateIsNull(availableBook, user)).thenReturn(true);

        assertThatThrownBy(() -> borrowService.borrowBook(1L, "alice_client"))
                .isInstanceOf(BookNotAvailableException.class)
                .hasMessageContaining("already have an active borrow");
    }

    @Test
    @DisplayName("borrowBook: should throw BookNotAvailableException when no copies left")
    void borrowBook_outOfStock() {
        when(bookRepository.findById(2L)).thenReturn(Optional.of(outOfStockBook));
        when(userRepository.findByUsername("alice_client")).thenReturn(Optional.of(user));
        when(borrowRecordRepository.existsByBookAndUserAndReturnDateIsNull(outOfStockBook, user)).thenReturn(false);

        assertThatThrownBy(() -> borrowService.borrowBook(2L, "alice_client"))
                .isInstanceOf(BookNotAvailableException.class);

        verify(bookRepository, never()).saveAndFlush(any());
    }

    // ── returnBook ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("returnBook: success — increments available copies and stamps return date")
    void returnBook_success() {
        Book borrowedBook = Book.builder()
                .id(3L).totalCopies(1).availableCopies(0).build();
        
        BorrowRecord openRecord = BorrowRecord.builder()
                .id(101L).book(borrowedBook).user(user)
                .borrowDate(LocalDate.now().minusDays(5))
                .build();

        when(bookRepository.findById(3L)).thenReturn(Optional.of(borrowedBook));
        when(userRepository.findByUsername("alice_client")).thenReturn(Optional.of(user));
        when(borrowRecordRepository.findByBookAndUserAndReturnDateIsNull(borrowedBook, user))
                .thenReturn(Optional.of(openRecord));
        when(bookRepository.save(borrowedBook)).thenReturn(borrowedBook);
        when(borrowRecordRepository.save(openRecord)).thenReturn(openRecord);
        when(borrowRecordMapper.toResponse(openRecord)).thenReturn(sampleResponse);

        borrowService.returnBook(3L, "alice_client");

        assertThat(borrowedBook.getAvailableCopies()).isEqualTo(1); // 0 -> 1
        assertThat(openRecord.getReturnDate()).isEqualTo(LocalDate.now());
    }

    @Test
    @DisplayName("returnBook: should throw BorrowRecordNotFoundException when user has no active borrow for this book")
    void returnBook_noActiveRecordForUser() {
        Book book = Book.builder().id(4L).build();
        
        when(bookRepository.findById(4L)).thenReturn(Optional.of(book));
        when(userRepository.findByUsername("alice_client")).thenReturn(Optional.of(user));
        when(borrowRecordRepository.findByBookAndUserAndReturnDateIsNull(book, user))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> borrowService.returnBook(4L, "alice_client"))
                .isInstanceOf(BorrowRecordNotFoundException.class);
    }

    // ── getAllBorrowRecords ───────────────────────────────────────────────────

    @Test
    @DisplayName("getAllBorrowRecords: should return simple list")
    void getAllBorrowRecords_success() {
        when(borrowRecordRepository.findAll()).thenReturn(List.of(activeBorrowRecord));
        when(borrowRecordMapper.toResponse(activeBorrowRecord)).thenReturn(sampleResponse);

        List<BorrowRecordResponse> result = borrowService.getAllBorrowRecords();

        assertThat(result).hasSize(1);
        verify(borrowRecordRepository).findAll();
    }
}
