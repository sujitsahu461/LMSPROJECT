package com.library.lms.service;

import com.library.lms.entity.Book;
import com.library.lms.entity.IssueRecord;
import com.library.lms.entity.IssueRecord.IssueStatus;
import com.library.lms.entity.User;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.IssueRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for Issue/Return operations.
 * Coordinates book availability changes with IssueRecord lifecycle.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class IssueService {

    private final IssueRecordRepository issueRecordRepository;
    private final BookService           bookService;
    private final UserService           userService;

    // ── READ ──────────────────────────────────────────────────────────────────

    /** All issue records (admin view) */
    @Transactional(readOnly = true)
    public List<IssueRecord> findAll() {
        return issueRecordRepository.findAllByOrderByIssueDateDesc();
    }

    /** Issue records for a specific user */
    @Transactional(readOnly = true)
    public List<IssueRecord> findByUser(String username) {
        User user = userService.findByUsername(username);
        return issueRecordRepository.findByUserOrderByIssueDateDesc(user);
    }

    /** All currently active (ISSUED) records */
    @Transactional(readOnly = true)
    public List<IssueRecord> findActiveIssues() {
        return issueRecordRepository.findByStatus(IssueStatus.ISSUED);
    }

    /** Find a single record by ID */
    @Transactional(readOnly = true)
    public IssueRecord findById(Long id) {
        return issueRecordRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Issue record not found with id: " + id));
    }

    // ── ISSUE ─────────────────────────────────────────────────────────────────

    /**
     * Issue a book to a user.
     * Guards: book must be available; user must not already have it issued.
     *
     * @param bookId   ID of book to issue
     * @param username username of the borrower
     * @return created IssueRecord
     */
    public IssueRecord issueBook(Long bookId, String username) {
        Book book = bookService.findById(bookId);
        User user = userService.findByUsername(username);

        // Guard: book must have available copies
        if (!book.isAvailable()) {
            throw new IllegalStateException(
                "No available copies of '" + book.getTitle() + "'. Please check back later.");
        }

        // Guard: user must not already have this book issued
        issueRecordRepository.findByUserAndBookAndStatus(user, book, IssueStatus.ISSUED)
            .ifPresent(r -> {
                throw new IllegalStateException(
                    "You have already borrowed '" + book.getTitle() + "'. Please return it first.");
            });

        // Decrement available copies atomically
        bookService.decrementAvailable(book);

        // Create the issue record
        IssueRecord record = IssueRecord.builder()
            .user(user)
            .book(book)
            .issueDate(LocalDate.now())
            .status(IssueStatus.ISSUED)
            .build();

        log.info("Issuing book '{}' (id={}) to user '{}'", book.getTitle(), bookId, username);
        return issueRecordRepository.save(record);
    }

    // ── RETURN ────────────────────────────────────────────────────────────────

    /**
     * Return a previously issued book.
     * Marks the record RETURNED, sets returnDate, and increments availability.
     *
     * @param recordId  ID of the IssueRecord to close
     * @param username  username performing the return (for security check)
     * @return updated IssueRecord
     */
    public IssueRecord returnBook(Long recordId, String username) {
        IssueRecord record = findById(recordId);

        // Security: only the borrower or an admin can return
        boolean isOwner = record.getUser().getUsername().equals(username);
        if (!isOwner) {
            // Admin callers pass "SYSTEM"; allow it
            boolean isSystem = "SYSTEM".equals(username);
            if (!isSystem) {
                throw new SecurityException("You can only return your own books.");
            }
        }

        // Guard: must still be ISSUED
        if (record.getStatus() == IssueStatus.RETURNED) {
            throw new IllegalStateException("This book has already been returned.");
        }

        // Increment available copies
        bookService.incrementAvailable(record.getBook());

        // Close the record
        record.setStatus(IssueStatus.RETURNED);
        record.setReturnDate(LocalDate.now());

        log.info("Returning book '{}' for user '{}'",
            record.getBook().getTitle(), record.getUser().getUsername());
        return issueRecordRepository.save(record);
    }

    // ── ADMIN RETURN ──────────────────────────────────────────────────────────

    /** Admin-initiated return (bypasses user check) */
    public IssueRecord adminReturn(Long recordId) {
        return returnBook(recordId, "SYSTEM");
    }
}
