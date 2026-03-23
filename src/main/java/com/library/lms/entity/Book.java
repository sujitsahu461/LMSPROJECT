package com.library.lms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Represents a physical book in the library.
 * Tracks total copies and currently available copies for issue management.
 */
@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be 1–200 characters")
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank(message = "ISBN is required")
    @Size(min = 10, max = 20, message = "ISBN must be 10–20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @NotNull(message = "Total copies is required")
    @Min(value = 1, message = "Total copies must be at least 1")
    @Column(nullable = false)
    private Integer totalCopies;

    /** Automatically set to totalCopies on creation; decrements/increments on issue/return */
    @Column(nullable = false)
    private int availableCopies;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(length = 500)
    private String description;

    @Size(max = 50, message = "Genre cannot exceed 50 characters")
    @Column(length = 50)
    private String genre;

    /**
     * Many books can belong to one author.
     * LAZY fetch is the JPA default and preferred for performance.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    @NotNull(message = "Author is required")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Author author;

    /** Ensures availableCopies is initialized when totalCopies is set on new book */
    @PrePersist
    public void prePersist() {
        if (this.availableCopies == 0 && this.totalCopies != null) {
            this.availableCopies = this.totalCopies;
        }
    }

    /** Convenience check used in service layer */
    public boolean isAvailable() {
        return this.availableCopies > 0;
    }
}
