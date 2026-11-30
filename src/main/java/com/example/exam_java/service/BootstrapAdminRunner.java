package com.example.exam_java.service;

import com.example.exam_java.entity.Role;
import com.example.exam_java.exception.ValidationException;
import com.example.exam_java.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Initialisation sécurisée du premier compte ADMIN via le profil bootstrap.
 * Ce profil est désactivé par défaut et doit être retiré après la création du premier ADMIN.
 */
@Slf4j
@Component
@Profile("bootstrap")
@RequiredArgsConstructor
public class BootstrapAdminRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final InputValidator validator;
    private final Environment environment;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            log.info("Profil bootstrap actif : un compte ADMIN existe déjà. Aucune modification effectuée.");
            return;
        }

        String name = environment.getProperty("BOOTSTRAP_ADMIN_NAME");
        String email = environment.getProperty("BOOTSTRAP_ADMIN_EMAIL");
        String password = environment.getProperty("BOOTSTRAP_ADMIN_PASSWORD");

        if (name == null || email == null || password == null) {
            throw new IllegalStateException(
                    "Initialisation bootstrap interrompue : les variables BOOTSTRAP_ADMIN_NAME, "
                            + "BOOTSTRAP_ADMIN_EMAIL et BOOTSTRAP_ADMIN_PASSWORD sont obligatoires."
            );
        }

        String normalizedEmail = validator.normalizeEmail(email);
        if (normalizedEmail != null && userRepository.existsByEmail(normalizedEmail)) {
            throw new IllegalStateException(
                    "Initialisation bootstrap interrompue : l'email choisi est déjà attribué à un compte existant."
            );
        }

        try {
            var created = userService.createUser(name, email, password, Role.ADMIN);
            log.info("Premier compte ADMIN initialisé avec succès (email={}).", created.email());
        } catch (ValidationException ex) {
            throw new IllegalStateException(
                    "Initialisation bootstrap interrompue : données invalides (" + ex.getErrors().keySet() + ").",
                    ex
            );
        }
    }
}
