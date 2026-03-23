package com.library.lms.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Represents a security role (e.g., ROLE_ADMIN, ROLE_USER).
 * Used by Spring Security for authorization.
 */
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Role name must follow Spring Security convention: ROLE_XXX */
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Override
    public String toString() {
        return name;
    }
}
