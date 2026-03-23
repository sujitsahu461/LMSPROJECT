package com.library.lms.controller;

import com.library.lms.dto.UserDto;
import com.library.lms.entity.User;
import com.library.lms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * MVC Controller for User management (Admin only).
 *
 * URL structure:
 *   GET  /admin/users           → list all users
 *   GET  /admin/users/new       → create user form
 *   POST /admin/users           → save user
 *   GET  /admin/users/{id}/edit → edit user form
 *   POST /admin/users/{id}      → update user
 *   POST /admin/users/{id}/toggle → toggle enabled state
 */
@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ── LIST ──────────────────────────────────────────────────────────────────

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    // ── CREATE FORM ───────────────────────────────────────────────────────────

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("userDto", new UserDto());
        model.addAttribute("roles", userService.findAllRoles());
        model.addAttribute("formTitle", "Create New User");
        model.addAttribute("formAction", "/admin/users");
        return "users/form";
    }

    // ── SAVE ─────────────────────────────────────────────────────────────────

    @PostMapping
    public String createUser(@Valid @ModelAttribute("userDto") UserDto userDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", userService.findAllRoles());
            model.addAttribute("formTitle", "Create New User");
            model.addAttribute("formAction", "/admin/users");
            return "users/form";
        }

        userService.createUser(userDto);
        redirectAttributes.addFlashAttribute("successMessage",
            "User '" + userDto.getUsername() + "' created successfully!");
        return "redirect:/admin/users";
    }

    // ── EDIT FORM ─────────────────────────────────────────────────────────────

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        User user     = userService.findById(id);
        UserDto dto   = userService.toDto(user);

        model.addAttribute("userDto", dto);
        model.addAttribute("roles", userService.findAllRoles());
        model.addAttribute("formTitle", "Edit User: " + user.getUsername());
        model.addAttribute("formAction", "/admin/users/" + id);
        return "users/form";
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @PostMapping("/{id}")
    public String updateUser(@PathVariable Long id,
                             @Valid @ModelAttribute("userDto") UserDto userDto,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", userService.findAllRoles());
            model.addAttribute("formTitle", "Edit User");
            model.addAttribute("formAction", "/admin/users/" + id);
            return "users/form";
        }

        userService.updateUser(id, userDto);
        redirectAttributes.addFlashAttribute("successMessage",
            "User updated successfully!");
        return "redirect:/admin/users";
    }

    // ── TOGGLE ENABLED ────────────────────────────────────────────────────────

    @PostMapping("/{id}/toggle")
    public String toggleEnabled(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        userService.toggleEnabled(id);
        redirectAttributes.addFlashAttribute("successMessage", "User status updated.");
        return "redirect:/admin/users";
    }
}
