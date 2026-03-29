package com.wisely.library.integration.config;

import com.wisely.library.entity.Role;
import com.wisely.library.entity.User;
import com.wisely.library.enums.UserRole;
import com.wisely.library.repository.RoleRepository;
import com.wisely.library.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Configuration
@Profile("test")
public class TestDataConfig implements ApplicationListener<ContextRefreshedEvent> {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void onApplicationEvent(ContextRefreshedEvent event) {
        initTestData();
    }

    private void initTestData() {
        // Create ADMIN role if not exists
        Role adminRole = roleRepository.findByName(UserRole.ADMIN)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440000"));
                    role.setName(UserRole.ADMIN);
                    role.setDescription("Administrador");
                    return roleRepository.save(role);
                });

        // Create LIBRARIAN role if not exists
        roleRepository.findByName(UserRole.LIBRARIAN)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440001"));
                    role.setName(UserRole.LIBRARIAN);
                    role.setDescription("Bibliotecario");
                    return roleRepository.save(role);
                });

        // Create admin user if not exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setId(UUID.fromString("550e8400-e29b-41d4-a716-446655440100"));
            admin.setUsername("admin");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@wisely.library");
            admin.setActive(true);
            admin.setEmailVerified(true);
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
        }
    }
}
