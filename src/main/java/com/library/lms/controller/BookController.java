package com.library.lms.controller;

import com.library.lms.dto.BookDto;
import com.library.lms.entity.Book;
import com.library.lms.service.AuthorService;
import com.library.lms.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for Book management.
 *
 * URL structure:
 *   GET  /books            → paginated list (all authenticated users)
 *   GET  /books/{id}       → book detail
 *   GET  /admin/books/new  → create form (ADMIN only)
 *   POST /admin/books      → save new book
 *   GET  /admin/books/{id}/edit → edit form
 *   POST /admin/books/{id} → update book
 *   POST /admin/books/{id}/delete → delete book
 */
@Controller
@RequiredArgsConstructor
public class BookController {

    private final BookService   bookService;
    private final AuthorService authorService;

    // ── LIST (paginated + search) ─────────────────────────────────────────────

    @GetMapping("/books")
    public String listBooks(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            Model model) {

        Page<Book> bookPage = bookService.search(keyword, page, size);

        model.addAttribute("books", bookPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bookPage.getTotalPages());
        model.addAttribute("totalItems", bookPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageSize", size);

        return "books/list";
    }

    // ── DETAIL ───────────────────────────────────────────────────────────────

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model) {
        Book book = bookService.findById(id);
        model.addAttribute("book", book);
        return "books/detail";
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────

    @GetMapping("/admin/books/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("bookDto", new BookDto());
        model.addAttribute("authors", authorService.findAll());
        model.addAttribute("formTitle", "Add New Book");
        model.addAttribute("formAction", "/admin/books");
        return "books/form";
    }

    // ── SAVE NEW ─────────────────────────────────────────────────────────────

    @PostMapping("/admin/books")
    @PreAuthorize("hasRole('ADMIN')")
    public String createBook(@Valid @ModelAttribute("bookDto") BookDto bookDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.findAll());
            model.addAttribute("formTitle", "Add New Book");
            model.addAttribute("formAction", "/admin/books");
            return "books/form";
        }

        bookService.create(bookDto);
        redirectAttributes.addFlashAttribute("successMessage",
            "Book '" + bookDto.getTitle() + "' added successfully!");
        return "redirect:/books";
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/admin/books/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        Book book     = bookService.findById(id);
        BookDto dto   = bookService.toDto(book);

        model.addAttribute("bookDto", dto);
        model.addAttribute("authors", authorService.findAll());
        model.addAttribute("formTitle", "Edit Book");
        model.addAttribute("formAction", "/admin/books/" + id);
        return "books/form";
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @PostMapping("/admin/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateBook(@PathVariable Long id,
                             @Valid @ModelAttribute("bookDto") BookDto bookDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("authors", authorService.findAll());
            model.addAttribute("formTitle", "Edit Book");
            model.addAttribute("formAction", "/admin/books/" + id);
            return "books/form";
        }

        bookService.update(id, bookDto);
        redirectAttributes.addFlashAttribute("successMessage",
            "Book updated successfully!");
        return "redirect:/books";
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @PostMapping("/admin/books/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteBook(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        Book book = bookService.findById(id);
        bookService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage",
            "Book '" + book.getTitle() + "' deleted.");
        return "redirect:/books";
    }
}
