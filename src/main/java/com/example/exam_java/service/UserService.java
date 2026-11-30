package com.example.exam_java.service;

import com.example.exam_java.dto.UserCreateRequest;
import com.example.exam_java.dto.UserResponse;
import com.example.exam_java.dto.UserUpdateRequest;
import com.example.exam_java.entity.Role;
import com.example.exam_java.entity.User;
import com.example.exam_java.exception.EmailAlreadyExistsException;
import com.example.exam_java.exception.ResourceNotFoundException;
import com.example.exam_java.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Service métier pour la gestion des utilisateurs.
 */
@Service
@RequiredArgsConstructor
public class UserService {

    private static final String EMAIL_CONSTRAINT_NAME = "uk_users_email";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final InputValidator validator;

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = getExistingUser(id);
        return toResponse(user);
    }

    @Transactional
    public UserResponse createByAdmin(UserCreateRequest request) {
        if (request == null) {
            throw new com.example.exam_java.exception.ValidationException("Données invalides", Map.of());
        }
        return createUser(request.getName(), request.getEmail(), request.getPassword(), request.getRole());
    }

    @Transactional
    public UserResponse createUser(String rawName, String rawEmail, String rawPassword, Role role) {
        Map<String, String> errors = validator.newErrorsMap();
        String name = validator.validateAndNormalizeName(rawName, errors);
        String email = validator.validateAndNormalizeEmail(rawEmail, errors);
        validator.validatePassword(rawPassword, true, errors);
        Role validRole = validator.validateRole(role, errors);
        validator.throwIfErrors(errors);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Cet email est déjà utilisé");
        }

        User user = User.builder()
                .name(name)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(validRole)
                .build();

        User saved = saveWithEmailConflictCheck(user);
        return toResponse(saved);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getExistingUser(id);

        Map<String, String> errors = validator.newErrorsMap();
        String name = validator.validateAndNormalizeName(request.getName(), errors);
        String email = validator.validateAndNormalizeEmail(request.getEmail(), errors);
        Role validRole = validator.validateRole(request.getRole(), errors);

        if (request.isPasswordProvided()) {
            if (request.getPassword() == null) {
                errors.put("password", "Le mot de passe ne peut pas être null lorsqu'il est fourni");
            } else {
                validator.validatePassword(request.getPassword(), true, errors);
            }
        }
        validator.throwIfErrors(errors);

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new EmailAlreadyExistsException("Cet email est déjà utilisé");
        }

        user.setName(name);
        user.setEmail(email);
        user.setRole(validRole);
        if (request.isPasswordProvided()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        User saved = saveWithEmailConflictCheck(user);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        User user = getExistingUser(id);
        userRepository.delete(user);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    private User getExistingUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
    }

    private User saveWithEmailConflictCheck(User user) {
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            if (isEmailUniqueConstraintViolation(ex)) {
                throw new EmailAlreadyExistsException("Cet email est déjà utilisé");
            }
            throw ex;
        }
    }

    private boolean isEmailUniqueConstraintViolation(Throwable ex) {
        Throwable current = ex;
        while (current != null) {
            if (current instanceof ConstraintViolationException cve) {
                String constraintName = cve.getConstraintName();
                if (constraintName != null && constraintName.toLowerCase().contains(EMAIL_CONSTRAINT_NAME)) {
                    return true;
                }
            }
            String message = current.getMessage();
            if (message != null && message.toLowerCase().contains(EMAIL_CONSTRAINT_NAME)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
