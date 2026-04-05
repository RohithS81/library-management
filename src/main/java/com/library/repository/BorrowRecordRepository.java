package com.library.repository;

import com.library.entity.Book;
import com.library.entity.BorrowRecord;
import com.library.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    /**
     * Fetch all borrow records with related entities to prevent lazy loading/500
     * errors.
     */
    @Override
    @NonNull
    @EntityGraph(attributePaths = { "book", "user" })
    List<BorrowRecord> findAll();

    /**
     * Find all active (not yet returned) borrow records for a given book.
     */
    List<BorrowRecord> findByBookAndReturnDateIsNull(Book book);

    /**
     * Find the specific active (unreturned) borrow record for a book AND a user.
     * Used for optimized returns.
     */
    Optional<BorrowRecord> findByBookAndUserAndReturnDateIsNull(Book book, User user);

    /**
     * Check whether a specific user already has an active (unreturned) copy of this
     * book.
     */
    boolean existsByBookAndUserAndReturnDateIsNull(Book book, User user);

    /**
     * Check whether the book has at least one active (unreturned) borrow record.
     */
    boolean existsByBookAndReturnDateIsNull(Book book);
}
