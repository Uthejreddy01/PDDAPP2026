package com.oralrehab.backend.config;

import com.oralrehab.backend.model.Exercise;
import com.oralrehab.backend.repository.ExerciseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(ExerciseRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                System.out.println("Seeding default exercises...");
                repository.saveAll(List.of(
                    new Exercise(null, "Jaw Stretch", "Gently open your mouth as wide as comfortable and hold.", "https://example.com/video1", "Range of Motion"),
                    new Exercise(null, "Tongue Press", "Press your tongue against the roof of your mouth and hold.", "https://example.com/video2", "Strength"),
                    new Exercise(null, "Side-to-Side Move", "Move your lower jaw slowly from side to side.", "https://example.com/video3", "Flexibility"),
                    new Exercise(null, "Resistance Opening", "Place your thumb under your chin and provide light resistance while opening.", "https://example.com/video4", "Strength"),
                    new Exercise(null, "Lip Pucker", "Pucker your lips as if to kiss and hold.", "https://example.com/video5", "Flexibility")
                ));
                System.out.println("Seeding complete.");
            }
        };
    }
}
