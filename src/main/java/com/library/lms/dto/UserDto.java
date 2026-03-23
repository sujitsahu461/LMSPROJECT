package com.library.lms.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Set;
import java.util.HashSet;

/**
 * Data Transfer Object for User creation form.
 * Password is stored as plaintext here; service layer hashes it before saving.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be 3–50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    private String username;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private boolean enabled = true;

    /** Role IDs selected in the form */
    @Builder.Default
    private Set<Long> roleIds = new HashSet<>();
}
