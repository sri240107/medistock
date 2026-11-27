package com.medistock.medistock.config;

import com.medistock.medistock.entity.Role;
import com.medistock.medistock.entity.User;
import com.medistock.medistock.repository.RoleRepository;
import com.medistock.medistock.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(
        name = "medistock.bootstrap.admin.enabled",
        havingValue = "true"
)
public class AdminBootstrapRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public AdminBootstrapRunner(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            Environment environment) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    @Transactional
    public void run(String... args) {

        String email = required("medistock.bootstrap.admin.email")
                .trim().toLowerCase();

        String username = required("medistock.bootstrap.admin.username")
                .trim().toLowerCase();

        String fullName = required("medistock.bootstrap.admin.name")
                .trim();

        String password = required("medistock.bootstrap.admin.password");

        if (password.length() < 12) {
            throw new IllegalStateException(
                    "Admin password must contain at least 12 characters."
            );
        }

        if (userRepository.existsByEmail(email)
                || userRepository.existsByUsername(username)) {
            throw new IllegalStateException(
                    "Admin email or username already exists. No account created."
            );
        }

        Role adminRole = roleRepository.findByRoleName("ADMIN")
                .orElseThrow(() -> new IllegalStateException(
                        "ADMIN role is missing from the database."
                ));

        User admin = new User();
        admin.setFullName(fullName);
        admin.setEmail(email);
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRoleId(adminRole.getRoleId());
        admin.setActive(true);

        userRepository.save(admin);

        System.out.println(
                "MediStock: Initial Admin account created successfully."
        );
    }

    private String required(String property) {
        String value = environment.getProperty(property);

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Missing required Admin bootstrap configuration: "
                            + property
            );
        }

        return value;
    }
}
