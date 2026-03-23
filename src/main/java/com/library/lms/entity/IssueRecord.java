package com.library.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

/**
 * Tracks every book issue and return transaction.
 * Status transitions: ISSUED → RETURNED.
 */
@Entity
@Table(name = "issue_records")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IssueRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The user who borrowed the book */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    /** The book that was issued */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Book book;

    /** Date the book was issued */
    @Column(nullable = false)
    private LocalDate issueDate;

    /** Date the book was returned; null while still ISSUED */
    private LocalDate returnDate;

    /** Current status of this issue record */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueStatus status;

    /** Enum for the two possible states of an issue record */
    public enum IssueStatus {
        ISSUED, RETURNED
    }

    /** Convenience: set issueDate to today on first persist */
    @PrePersist
    public void prePersist() {
        if (this.issueDate == null) {
            this.issueDate = LocalDate.now();
        }
        if (this.status == null) {
            this.status = IssueStatus.ISSUED;
        }
    }
}
