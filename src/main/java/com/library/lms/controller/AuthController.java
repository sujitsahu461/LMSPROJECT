package com.library.lms.controller;

import com.library.lms.entity.IssueRecord;
import com.library.lms.service.BookService;
import com.library.lms.service.IssueService;
import com.library.lms.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Handles authentication pages (login) and the post-login dashboard.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final BookService  bookService;
    private final UserService  userService;
    private final IssueService issueService;

    // ── Login ─────────────────────────────────────────────────────────────────

    /** Show the custom login page */
    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Invalid username or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", "You have been logged out successfully.");
        }
        return "auth/login";
    }

    // ── Dashboard ─────────────────────────────────────────────────────────────

    /**
     * Main dashboard shown after login.
     * Admins see system-wide stats; users see their own borrowing history.
     */
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        boolean isAdmin = auth.getAuthorities()
            .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        model.addAttribute("username", auth.getName());
        model.addAttribute("isAdmin", isAdmin);

        if (isAdmin) {
            // Admin dashboard: system stats
            long totalBooks   = bookService.findAll(0, Integer.MAX_VALUE).getTotalElements();
            long totalUsers   = userService.findAll().size();
            long activeIssues = issueService.findActiveIssues().size();
            long totalAuthors = 0; // populated via author service if wired

            model.addAttribute("totalBooks", totalBooks);
            model.addAttribute("totalUsers", totalUsers);
            model.addAttribute("activeIssues", activeIssues);

            // Recent 5 issues for quick view
            List<IssueRecord> recentIssues = issueService.findAll()
                .stream().limit(5).toList();
            model.addAttribute("recentIssues", recentIssues);
        } else {
            // User dashboard: personal borrow history
            List<IssueRecord> myIssues = issueService.findByUser(auth.getName());
            long activeCount = myIssues.stream()
                .filter(r -> r.getStatus() == IssueRecord.IssueStatus.ISSUED).count();

            model.addAttribute("myIssues", myIssues.stream().limit(5).toList());
            model.addAttribute("activeCount", activeCount);
        }

        return "dashboard";
    }
}
