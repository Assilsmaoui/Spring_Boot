package com.iit.training.config;

import com.iit.training.entity.Role;
import com.iit.training.entity.Utilisateur;
import com.iit.training.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Créer l'admin par défaut si non existant
        if (utilisateurRepository.findByUsername("admin").isEmpty()) {
            Utilisateur admin = new Utilisateur();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@formation.com");
            admin.setRole(Role.ADMIN);
            admin.setEnabled(true);
            
            utilisateurRepository.save(admin);
            System.out.println("✓ Admin créé: admin / admin123");
        }

        // Créer un formateur test
        if (utilisateurRepository.findByUsername("formateur").isEmpty()) {
            Utilisateur formateur = new Utilisateur();
            formateur.setUsername("formateur");
            formateur.setPassword(passwordEncoder.encode("formateur123"));
            formateur.setEmail("formateur@formation.com");
            formateur.setRole(Role.FORMATEUR);
            formateur.setEnabled(true);
            
            utilisateurRepository.save(formateur);
            System.out.println("✓ Formateur créé: formateur / formateur123");
        }

        // Créer un étudiant test
        if (utilisateurRepository.findByUsername("etudiant").isEmpty()) {
            Utilisateur etudiant = new Utilisateur();
            etudiant.setUsername("etudiant");
            etudiant.setPassword(passwordEncoder.encode("etudiant123"));
            etudiant.setEmail("etudiant@formation.com");
            etudiant.setRole(Role.ETUDIANT);
            etudiant.setEnabled(true);
            
            utilisateurRepository.save(etudiant);
            System.out.println("✓ Étudiant créé: etudiant / etudiant123");
        }
    }
}