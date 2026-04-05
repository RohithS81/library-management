package com.library.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    @Builder.Default
    private int totalCopies = 1;

    @Column(nullable = false)
    @Builder.Default
    private int availableCopies = 1;

    /**
     * Optimistic locking version field.
     * Prevents race conditions when multiple clients try to borrow the same book
     * concurrently.
     */
    @Version
    private Long version;
}
