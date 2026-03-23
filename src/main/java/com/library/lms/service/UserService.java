package com.library.lms.service;

import com.library.lms.dto.UserDto;
import com.library.lms.entity.Role;
import com.library.lms.entity.User;
import com.library.lms.exception.DuplicateResourceException;
import com.library.lms.exception.ResourceNotFoundException;
import com.library.lms.repository.RoleRepository;
import com.library.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service layer for User and Role management.
 * Handles user creation, role assignment, and password encoding.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository  userRepository;
    private final RoleRepository  roleRepository;
    private final PasswordEncoder passwordEncoder;

    // ── READ ──────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    @Transactional(readOnly = true)
    public List<Role> findAllRoles() {
        return roleRepository.findAll();
    }

    // ── WRITE ─────────────────────────────────────────────────────────────────

    /**
     * Create a new user from the registration DTO.
     * Encodes the password with BCrypt before persisting.
     */
    public User createUser(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new DuplicateResourceException("Username '" + dto.getUsername() + "' is already taken");
        }

        Set<Role> roles = resolveRoles(dto.getRoleIds());

        User user = User.builder()
            .username(dto.getUsername())
            .password(passwordEncoder.encode(dto.getPassword()))
            .enabled(dto.isEnabled())
            .roles(roles)
            .build();

        log.info("Creating user: {} with roles: {}", dto.getUsername(), roles);
        return userRepository.save(user);
    }

    /**
     * Update an existing user.
     * Password is only updated if a new one is provided in the DTO.
     */
    public User updateUser(Long id, UserDto dto) {
        User existing = findById(id);

        // Check username uniqueness (allow same name for same user)
        userRepository.findByUsername(dto.getUsername()).ifPresent(u -> {
            if (!u.getId().equals(id)) {
                throw new DuplicateResourceException("Username '" + dto.getUsername() + "' is already taken");
            }
        });

        existing.setUsername(dto.getUsername());
        existing.setEnabled(dto.isEnabled());
        existing.setRoles(resolveRoles(dto.getRoleIds()));

        // Update password only if a new one was provided
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        log.info("Updating user id={}: {}", id, dto.getUsername());
        return userRepository.save(existing);
    }

    /** Toggle a user's enabled status */
    public void toggleEnabled(Long id) {
        User user = findById(id);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
        log.info("Toggled enabled for user {}: {}", user.getUsername(), user.isEnabled());
    }

    /** Convert User entity → UserDto for pre-populating edit forms */
    public UserDto toDto(User user) {
        Set<Long> roleIds = new HashSet<>();
        user.getRoles().forEach(r -> roleIds.add(r.getId()));

        return UserDto.builder()
            .id(user.getId())
            .username(user.getUsername())
            .password("")   // never send password back to UI
            .enabled(user.isEnabled())
            .roleIds(roleIds)
            .build();
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    /** Load Role entities from a set of IDs; defaults to ROLE_USER if empty */
    private Set<Role> resolveRoles(Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            Role defaultRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new ResourceNotFoundException("Default role ROLE_USER not found"));
            return new HashSet<>(Set.of(defaultRole));
        }
        return new HashSet<>(roleRepository.findAllById(roleIds));
    }
}
