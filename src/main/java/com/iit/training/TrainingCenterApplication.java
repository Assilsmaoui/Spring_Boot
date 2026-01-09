package com.iit.training;

import com.iit.training.service.UtilisateurService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TrainingCenterApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrainingCenterApplication.class, args);
    }
    
    @Bean
    CommandLineRunner initDatabase(UtilisateurService utilisateurService) {
        return args -> {
            System.out.println("\n==============================================");
            System.out.println("  Initialisation des utilisateurs de test");
            System.out.println("==============================================");
            utilisateurService.createDefaultUsers();
            System.out.println("==============================================\n");
        };
    }
}
