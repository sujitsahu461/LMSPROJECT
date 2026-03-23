package com.library.lms.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a book author.
 * One author can have many books (bidirectional OneToMany ↔ ManyToOne with Book).
 */
@Entity
@Table(name = "authors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Author name is required")
    @Size(min = 2, max = 100, message = "Author name must be 2–100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @Size(max = 500, message = "Bio cannot exceed 500 characters")
    @Column(length = 500)
    private String bio;

    /**
     * Mapped by "author" field in Book.
     * CascadeType.ALL allows saving books through the author.
     * Exclude from toString/equals to prevent circular references (Lombok @EqualsAndHashCode.Exclude).
     */
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Book> books = new ArrayList<>();
}
