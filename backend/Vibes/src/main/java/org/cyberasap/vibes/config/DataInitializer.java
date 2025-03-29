package org.cyberasap.vibes.config;


import org.cyberasap.vibes.domain.Authority;
import org.cyberasap.vibes.repository.IAuthorityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(IAuthorityRepository authorityRepository) {
        return args -> {
            if (authorityRepository.count() == 0) {
                Authority adminRole = new Authority();
                adminRole.setRole(Authority.ROLE_ADMIN);

                Authority moderatorRole = new Authority();
                moderatorRole.setRole(Authority.ROLE_MODERATOR);

                Authority eventCreatorRole = new Authority();
                eventCreatorRole.setRole(Authority.ROLE_EVENT_CREATOR);

                Authority userRole = new Authority();
                userRole.setRole(Authority.ROLE_USER);

                authorityRepository.saveAll(List.of(adminRole, moderatorRole, eventCreatorRole, userRole));
                System.out.println("Default roles added.");
            } else {
                System.out.println("Roles already exist. Skipping initialization.");
            }
        };
    }
}

