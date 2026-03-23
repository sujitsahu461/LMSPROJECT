package com.library.lms.controller;

import com.library.lms.entity.Author;
import com.library.lms.service.AuthorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for Author management (Admin only).
 *
 * URL structure:
 *   GET  /authors               → list all
 *   GET  /admin/authors/new     → create form
 *   POST /admin/authors         → save
 *   GET  /admin/authors/{id}/edit → edit form
 *   POST /admin/authors/{id}    → update
 *   POST /admin/authors/{id}/delete → delete
 */
@Controller
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    // ── LIST ──────────────────────────────────────────────────────────────────

    @GetMapping("/authors")
    public String listAuthors(@RequestParam(defaultValue = "") String keyword, Model model) {
        var authors = keyword.isBlank()
            ? authorService.findAll()
            : authorService.searchByName(keyword);

        model.addAttribute("authors", authors);
        model.addAttribute("keyword", keyword);
        return "authors/list";
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────

    @GetMapping("/admin/authors/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateForm(Model model) {
        model.addAttribute("author", new Author());
        model.addAttribute("formTitle", "Add New Author");
        model.addAttribute("formAction", "/admin/authors");
        return "authors/form";
    }

    // ── SAVE ─────────────────────────────────────────────────────────────────

    @PostMapping("/admin/authors")
    @PreAuthorize("hasRole('ADMIN')")
    public String createAuthor(@Valid @ModelAttribute("author") Author author,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Add New Author");
            model.addAttribute("formAction", "/admin/authors");
            return "authors/form";
        }

        authorService.save(author);
        redirectAttributes.addFlashAttribute("successMessage",
            "Author '" + author.getName() + "' added successfully!");
        return "redirect:/authors";
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/admin/authors/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable Long id, Model model) {
        Author author = authorService.findById(id);
        model.addAttribute("author", author);
        model.addAttribute("formTitle", "Edit Author");
        model.addAttribute("formAction", "/admin/authors/" + id);
        return "authors/form";
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @PostMapping("/admin/authors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateAuthor(@PathVariable Long id,
                               @Valid @ModelAttribute("author") Author author,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formTitle", "Edit Author");
            model.addAttribute("formAction", "/admin/authors/" + id);
            return "authors/form";
        }

        author.setId(id);
        authorService.save(author);
        redirectAttributes.addFlashAttribute("successMessage",
            "Author updated successfully!");
        return "redirect:/authors";
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @PostMapping("/admin/authors/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteAuthor(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        Author author = authorService.findById(id);
        authorService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage",
            "Author '" + author.getName() + "' deleted.");
        return "redirect:/authors";
    }
}
