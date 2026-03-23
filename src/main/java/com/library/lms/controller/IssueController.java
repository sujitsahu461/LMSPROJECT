package com.library.lms.controller;

import com.library.lms.entity.IssueRecord;
import com.library.lms.service.BookService;
import com.library.lms.service.IssueService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * MVC Controller for Issue/Return operations.
 *
 * URL structure:
 *   GET  /issues               → issue history (user sees own; admin sees all)
 *   GET  /issues/issue-form    → pick a book to issue
 *   POST /issues/issue         → submit issue
 *   POST /issues/{id}/return   → return a book
 *   POST /admin/issues/{id}/return → admin force-return
 */
@Controller
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;
    private final BookService  bookService;

    // ── HISTORY ───────────────────────────────────────────────────────────────

    @GetMapping("/issues")
    public String issueHistory(Authentication auth, Model model) {
        boolean isAdmin = auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        List<IssueRecord> records = isAdmin
            ? issueService.findAll()
            : issueService.findByUser(auth.getName());

        model.addAttribute("records", records);
        model.addAttribute("isAdmin", isAdmin);
        return "issues/history";
    }

    // ── ISSUE FORM ────────────────────────────────────────────────────────────

    @GetMapping("/issues/issue-form")
    public String showIssueForm(Model model) {
        model.addAttribute("availableBooks", bookService.findAvailableBooks());
        return "issues/issue-form";
    }

    // ── SUBMIT ISSUE ──────────────────────────────────────────────────────────

    @PostMapping("/issues/issue")
    public String issueBook(@RequestParam Long bookId,
                            Authentication auth,
                            RedirectAttributes redirectAttributes) {
        try {
            IssueRecord record = issueService.issueBook(bookId, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                "Book '" + record.getBook().getTitle() + "' issued successfully! Due for return within 14 days.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/issues";
    }

    // ── USER RETURN ───────────────────────────────────────────────────────────

    @PostMapping("/issues/{id}/return")
    public String returnBook(@PathVariable Long id,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {
        try {
            IssueRecord record = issueService.returnBook(id, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage",
                "Book '" + record.getBook().getTitle() + "' returned. Thank you!");
        } catch (IllegalStateException | SecurityException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/issues";
    }

    // ── ADMIN FORCE-RETURN ────────────────────────────────────────────────────

    @PostMapping("/admin/issues/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public String adminReturn(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        try {
            IssueRecord record = issueService.adminReturn(id);
            redirectAttributes.addFlashAttribute("successMessage",
                "Book '" + record.getBook().getTitle() + "' force-returned by admin.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/issues";
    }
}
