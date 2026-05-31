package com.bijenkorf.catalogue.config;

import com.bijenkorf.catalogue.kotlin.Seeds;
import com.bijenkorf.catalogue.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDateTime;

@Configuration
@Profile("!test")
public class DataLoader {

    @Bean
    CommandLineRunner seed(ProductRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            repository.saveAll(Seeds.defaults(LocalDateTime.now()));
        };
    }
}
