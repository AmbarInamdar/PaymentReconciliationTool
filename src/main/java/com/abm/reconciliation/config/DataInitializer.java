package com.abm.reconciliation.config;

import com.abm.reconciliation.entity.User;
import com.abm.reconciliation.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initializeUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            /*
             * Create ADMIN user
             */
            if (userRepository
                    .findByUsername("admin")
                    .isEmpty()) {

                User admin = new User();

                admin.setUsername("admin");

                admin.setPassword(
                        passwordEncoder.encode("admin123")
                );

                admin.setRole("ADMIN");

                admin.setEnabled(true);

                userRepository.save(admin);
            }


            /*
             * Create OPERATOR user
             */
            if (userRepository
                    .findByUsername("operator")
                    .isEmpty()) {

                User operator = new User();

                operator.setUsername("operator");

                operator.setPassword(
                        passwordEncoder.encode("operator123")
                );

                operator.setRole("OPERATOR");

                operator.setEnabled(true);

                userRepository.save(operator);
            }
        };
    }
}