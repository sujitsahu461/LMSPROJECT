package com.library.lms.service;

import com.library.lms.entity.Author;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Author management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthorService {

    private final AuthorRepository authorRepository;

    /** Return all authors (used for dropdowns and lists) */
    @Transactional(readOnly = true)
    public List<Author> findAll() {
        return authorRepository.findAll();
    }

    /** Find author by ID; throws if not found */
    @Transactional(readOnly = true)
    public Author findById(Long id) {
        return authorRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
    }

    /** Save a new or updated author */
    public Author save(Author author) {
        log.info("Saving author: {}", author.getName());
        return authorRepository.save(author);
    }

    /** Delete author by ID */
    public void deleteById(Long id) {
        Author author = findById(id);
        log.info("Deleting author: {}", author.getName());
        authorRepository.delete(author);
    }

    /** Search authors by name (partial match) */
    @Transactional(readOnly = true)
    public List<Author> searchByName(String name) {
        return authorRepository.findByNameContainingIgnoreCase(name);
    }
}
