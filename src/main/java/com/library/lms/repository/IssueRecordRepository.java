package com.library.lms.repository;

import com.library.lms.entity.IssueRecord;
import com.library.lms.entity.IssueRecord.IssueStatus;
import com.library.lms.entity.User;
import com.library.lms.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for IssueRecord entity.
 */
@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    /** All records for a specific user */
    List<IssueRecord> findByUser(User user);

    /** All records with a specific status */
    List<IssueRecord> findByStatus(IssueStatus status);

    /** All records for a specific user with given status */
    List<IssueRecord> findByUserAndStatus(User user, IssueStatus status);

    /** Check if user already has this book issued */
    Optional<IssueRecord> findByUserAndBookAndStatus(User user, Book book, IssueStatus status);

    /** All issue records ordered by date descending (for history) */
    List<IssueRecord> findAllByOrderByIssueDateDesc();

    /** All records for a user ordered by date */
    List<IssueRecord> findByUserOrderByIssueDateDesc(User user);

    /** Count active issues for a book */
    long countByBookAndStatus(Book book, IssueStatus status);
}
