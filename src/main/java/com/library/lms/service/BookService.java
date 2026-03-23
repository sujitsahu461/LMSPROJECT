package com.library.lms.service;

import com.library.lms.dto.BookDto;
import com.library.lms.entity.Author;
import com.library.lms.entity.Book;
import com.library.lms.exception.DuplicateResourceException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Book management.
 * Handles CRUD, search, and availability tracking.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorService  authorService;

    // ── READ ──────────────────────────────────────────────────────────────────

    /** Paginated list of all books */
    @Transactional(readOnly = true)
    public Page<Book> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        return bookRepository.findAll(pageable);
    }

    /** Paginated search by keyword (title or author name) */
    @Transactional(readOnly = true)
    public Page<Book> search(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("title").ascending());
        if (keyword == null || keyword.isBlank()) {
            return bookRepository.findAll(pageable);
        }
        return bookRepository.searchByTitleOrAuthor(keyword.trim(), pageable);
    }

    /** Find a single book by ID */
    @Transactional(readOnly = true)
    public Book findById(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    /** All books with available copies (for issue form) */
    @Transactional(readOnly = true)
    public List<Book> findAvailableBooks() {
        return bookRepository.findByAvailableCopiesGreaterThan(0);
    }

    // ── WRITE ─────────────────────────────────────────────────────────────────

    /** Create a new book from a DTO */
    public Book create(BookDto dto) {
        // Guard: duplicate ISBN
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new DuplicateResourceException("A book with ISBN " + dto.getIsbn() + " already exists");
        }
        Author author = authorService.findById(dto.getAuthorId());
        Book book = mapDtoToEntity(dto, new Book());
        book.setAuthor(author);
        book.setAvailableCopies(dto.getTotalCopies()); // set on first save
        log.info("Creating book: {} (ISBN: {})", dto.getTitle(), dto.getIsbn());
        return bookRepository.save(book);
    }

    /** Update an existing book from a DTO */
    public Book update(Long id, BookDto dto) {
        Book existing = findById(id);

        // Guard: ISBN uniqueness (allow same ISBN for the same book)
        bookRepository.findByIsbn(dto.getIsbn()).ifPresent(b -> {
            if (!b.getId().equals(id)) {
                throw new DuplicateResourceException("ISBN " + dto.getIsbn() + " is already used by another book");
            }
        });

        Author author = authorService.findById(dto.getAuthorId());

        // Recalculate available copies when total changes
        int delta = dto.getTotalCopies() - existing.getTotalCopies();
        int newAvailable = Math.max(0, existing.getAvailableCopies() + delta);

        mapDtoToEntity(dto, existing);
        existing.setAuthor(author);
        existing.setAvailableCopies(newAvailable);

        log.info("Updating book id={}: {}", id, dto.getTitle());
        return bookRepository.save(existing);
    }

    /** Delete a book by ID */
    public void deleteById(Long id) {
        Book book = findById(id);
        log.info("Deleting book: {} (id={})", book.getTitle(), id);
        bookRepository.delete(book);
    }

    // ── AVAILABILITY ──────────────────────────────────────────────────────────

    /** Decrement available copies when issuing */
    public void decrementAvailable(Book book) {
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies of '" + book.getTitle() + "'");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);
    }

    /** Increment available copies when returning */
    public void incrementAvailable(Book book) {
        if (book.getAvailableCopies() >= book.getTotalCopies()) {
            throw new IllegalStateException("All copies already returned for '" + book.getTitle() + "'");
        }
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);
    }

    // ── MAPPING ───────────────────────────────────────────────────────────────

    /** Convert BookDto → Book entity (shared by create and update) */
    private Book mapDtoToEntity(BookDto dto, Book book) {
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setTotalCopies(dto.getTotalCopies());
        book.setDescription(dto.getDescription());
        book.setGenre(dto.getGenre());
        return book;
    }

    /** Convert Book entity → BookDto (used when pre-populating edit form) */
    public BookDto toDto(Book book) {
        return BookDto.builder()
            .id(book.getId())
            .title(book.getTitle())
            .isbn(book.getIsbn())
            .totalCopies(book.getTotalCopies())
            .availableCopies(book.getAvailableCopies())
            .description(book.getDescription())
            .genre(book.getGenre())
            .authorId(book.getAuthor().getId())
            .build();
    }
}
