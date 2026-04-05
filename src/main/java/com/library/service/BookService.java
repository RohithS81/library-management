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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final BookMapper bookMapper;

    @Transactional
    public BookResponse addBook(BookRequest request) {
        log.info("Adding new book: title='{}', author='{}', copies={}",
                request.getTitle(), request.getAuthor(), request.getTotalCopies());

        // Duplicate check by title
        if (bookRepository.existsByTitle(request.getTitle())) {
            log.warn("Book with title '{}' already exists", request.getTitle());
            throw new BookAlreadyExistsException("Book with this name already exists. Update copies if needed.");
        }

        Book book = bookMapper.toEntity(request);
        Book saved = bookRepository.save(book);
        log.info("Book saved with id={}", saved.getId());
        return bookMapper.toResponse(saved);
    }

    @Transactional
    public void deleteBook(Long bookId, Integer quantity) {
        log.info("Attempting to delete book id={} (quantity: {})", bookId, quantity);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (quantity == null) {
            // Full deletion of the book record
            if (borrowRecordRepository.existsByBookAndReturnDateIsNull(book)) {
                log.warn("Cannot delete book id={} — copies are currently borrowed", bookId);
                throw new BookCurrentlyBorrowedException(bookId);
            }
            bookRepository.delete(book);
            log.info("Book id={} deleted entirely", bookId);
        } else {
            // Partial deletion (reducing inventory)
            if (book.getAvailableCopies() < quantity) {
                log.warn("Cannot remove {} copies of book id={} — only {} available",
                        quantity, bookId, book.getAvailableCopies());
                throw new BookNotAvailableException(bookId,
                        "Cannot remove requested copies — some are currently borrowed. " +
                                "Available for removal: " + book.getAvailableCopies());
            }

            book.setTotalCopies(book.getTotalCopies() - quantity);
            book.setAvailableCopies(book.getAvailableCopies() - quantity);

            if (book.getTotalCopies() <= 0) {
                bookRepository.delete(book);
                log.info("Book id={} deleted entirely as total copies reached 0", bookId);
            } else {
                bookRepository.save(book);
                log.info("Book id={} inventory reduced by {}. New total: {}, available: {}",
                        bookId, quantity, book.getTotalCopies(), book.getAvailableCopies());
            }
        }
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long bookId) {
        log.info("Fetching book id={}", bookId);
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        return bookMapper.toResponse(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponse> getAllBooks() {
        log.info("Fetching all books");
        return bookRepository.findAll().stream()
                .map(bookMapper::toResponse)
                .collect(Collectors.toList());
    }
}
