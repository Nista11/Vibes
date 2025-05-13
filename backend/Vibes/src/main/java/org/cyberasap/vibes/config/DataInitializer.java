package org.cyberasap.vibes.config;


import org.cyberasap.vibes.domain.entity.Authority;
import org.cyberasap.vibes.repository.IAuthorityRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initRoles(IAuthorityRepository authorityRepository) {
        return args -> {
            if (authorityRepository.count() == 0) {
                authorityRepository.saveAll(
                    Arrays.stream(Authority.Role.values())
                            .map(role -> new Authority(role.toString()))
                            .toList()
                );

                System.out.println("Default roles added.");
            } else {
                System.out.println("Roles already exist. Skipping initialization.");
            }
        };
    }
}

