package com.library.repository;

import com.library.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    /**
     * Check if a book with the given title already exists.
     */
    boolean existsByTitle(String title);

    /**
     * Find a book by its title.
     */
    Optional<Book> findByTitle(String title);
}
