package com.library.service;

import com.library.dto.response.BorrowRecordResponse;
import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import com.library.exception.BookNotAvailableException;
import com.library.exception.BookNotFoundException;
import com.library.exception.BorrowRecordNotFoundException;
import com.library.exception.UserNotFoundException;
import com.library.exception.UnauthorizedBookReturnException;
import com.library.mapper.BorrowRecordMapper;
import com.library.repository.BookRepository;
import com.library.repository.BorrowRecordRepository;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BorrowService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final BorrowRecordMapper borrowRecordMapper;

    @Transactional
    public BorrowRecordResponse borrowBook(Long bookId, String username) {
        log.info("Borrow request: bookId={}, username={}", bookId, username);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        // Duplicate Check: Prevent same user from borrowing the same book twice
        if (borrowRecordRepository.existsByBookAndUserAndReturnDateIsNull(book, user)) {
            log.warn("User '{}' already has an active borrow for book id={}", username, bookId);
            throw new BookNotAvailableException(bookId,
                    "You already have an active borrow for this book. Return it before borrowing again.");
        }

        if (book.getAvailableCopies() <= 0) {
            log.warn("Book id={} has no copies available for borrowing", bookId);
            throw new BookNotAvailableException(bookId);
        }

        // Decrement available copies
        book.setAvailableCopies(book.getAvailableCopies() - 1);

        try {
            bookRepository.saveAndFlush(book);
        } catch (ObjectOptimisticLockingFailureException ex) {
            log.error("Optimistic lock conflict on book id={} during borrow", bookId);
            throw new BookNotAvailableException(
                    bookId, "Concurrent request conflict — another client borrowed the last copy. Please try again.");
        }

        BorrowRecord record = BorrowRecord.builder()
                .book(book)
                .user(user)
                .borrowDate(LocalDate.now())
                .build();

        BorrowRecord saved = borrowRecordRepository.save(record);
        log.info("BorrowRecord created: id={}, bookId={}, username={}", saved.getId(), bookId, username);
        return borrowRecordMapper.toResponse(saved);
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long bookId, String username) {
        log.info("Return request: bookId={}, username={}", bookId, username);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        // Optimized Return: Find the specific active borrow record directly from
        // database
        BorrowRecord record = borrowRecordRepository.findByBookAndUserAndReturnDateIsNull(book, user)
                .orElseThrow(() -> new BorrowRecordNotFoundException(bookId));

        record.setReturnDate(LocalDate.now());

        // Increment available copies
        book.setAvailableCopies(book.getAvailableCopies() + 1);

        bookRepository.save(book);
        BorrowRecord updated = borrowRecordRepository.save(record);

        log.info("Book id={} returned by username={}, recordId={}", bookId, username, updated.getId());
        return borrowRecordMapper.toResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getAllBorrowRecords() {
        log.info("Fetching all borrow records");
        return borrowRecordRepository.findAll().stream()
                .map(borrowRecordMapper::toResponse)
                .collect(Collectors.toList());
    }
}
