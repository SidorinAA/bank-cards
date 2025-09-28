package com.example.bankcards.util;

import com.example.bankcards.entity.Roles;
import com.example.bankcards.entity.User;
import com.example.bankcards.entity.enums.Status;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GenerateUtil implements CommandLineRunner {

    private final BCryptPasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    private void generateAdmin() {
        if (userRepository.existsByUsernameOrEmail("admin", "admin@ya.ru")) {
            return;
        }

        User user = new User();
        Roles roleAmin = roleRepository.findByName("ROLE_ADMIN");
        List<Roles> adminRoles = new ArrayList<>();
        adminRoles.add(roleAmin);


        user.setUsername("admin");
        user.setEmail("admin@ya.ru");
        user.setFirstName("admin");
        user.setLastName("admin");
        user.setMiddleName("admin");
        user.setPassword(passwordEncoder.encode("admin"));
        user.setRoles(adminRoles);
        user.setStatus(Status.ACTIVE);

        log.info("IN generate admin {}", user.getUsername());
        userRepository.save(user);
    }

    @Override
    public void run(String... args) {
        generateAdmin();
    }
}
