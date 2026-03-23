package com.library.lms.repository;

import com.library.lms.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Book entity.
 * Includes search by title/author and availability filter.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /** Paginated search by title (case-insensitive) */
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /** Search by title for list view (no pagination) */
    List<Book> findByTitleContainingIgnoreCase(String title);

    /** Find by exact ISBN */
    Optional<Book> findByIsbn(String isbn);

    /** Find all available books (for issue form) */
    List<Book> findByAvailableCopiesGreaterThan(int copies);

    /** Full paginated list */
    Page<Book> findAll(Pageable pageable);

    /** JPQL: search across title AND author name */
    @Query("SELECT b FROM Book b JOIN b.author a " +
           "WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Book> searchByTitleOrAuthor(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByIsbn(String isbn);
}
