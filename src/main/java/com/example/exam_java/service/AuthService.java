package com.example.exam_java.service;

import com.example.exam_java.dto.AuthResponse;
import com.example.exam_java.dto.LoginRequest;
import com.example.exam_java.dto.RegisterRequest;
import com.example.exam_java.dto.UserResponse;
import com.example.exam_java.entity.Role;
import com.example.exam_java.entity.User;
import com.example.exam_java.exception.AuthenticationFailedException;
import com.example.exam_java.repository.UserRepository;
import com.example.exam_java.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Service gérant l'inscription publique et l'authentification par JWT.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String INVALID_CREDENTIALS_MESSAGE = "Identifiants invalides";

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final InputValidator validator;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (request.isRoleProvided()) {
            throw new com.example.exam_java.exception.ValidationException(
                    "role",
                    "Le rôle ne peut pas être fourni lors de l'inscription"
            );
        }
        return userService.createUser(request.getName(), request.getEmail(), request.getPassword(), Role.USER);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Map<String, String> errors = validator.newErrorsMap();
        String normalizedEmail = validator.normalizeEmail(request.getEmail());
        if (normalizedEmail == null || normalizedEmail.isEmpty()) {
            errors.put("email", "L'email est obligatoire");
        }
        if (request.getPassword() == null) {
            errors.put("password", "Le mot de passe est obligatoire");
        }
        validator.throwIfErrors(errors);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new AuthenticationFailedException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationFailedException(INVALID_CREDENTIALS_MESSAGE);
        }

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getTtlSeconds());
    }
}
