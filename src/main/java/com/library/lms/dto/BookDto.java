package com.library.lms.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Data Transfer Object for Book form (add/edit).
 * Decouples the Thymeleaf form from the JPA entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDto {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200, message = "Title must be 1–200 characters")
    private String title;

    @NotBlank(message = "ISBN is required")
    @Pattern(regexp = "^[0-9\\-X]{10,20}$", message = "Invalid ISBN format")
    private String isbn;

    @NotNull(message = "Total copies is required")
    @Min(value = 1, message = "Must have at least 1 copy")
    @Max(value = 1000, message = "Cannot exceed 1000 copies")
    private Integer totalCopies;

    private int availableCopies;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    @Size(max = 50, message = "Genre cannot exceed 50 characters")
    private String genre;

    @NotNull(message = "Author is required")
    private Long authorId;
}
