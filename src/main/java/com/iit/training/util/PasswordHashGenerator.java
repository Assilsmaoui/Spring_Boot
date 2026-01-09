package com.iit.training.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilitaire pour générer les hash BCrypt des mots de passe
 */
public class PasswordHashGenerator {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("==============================================");
        System.out.println("  Génération des hash BCrypt");
        System.out.println("==============================================");
        System.out.println();
        
        // Générer les hash pour les 3 utilisateurs
        String adminPassword = "admin123";
        String formateurPassword = "formateur123";
        String etudiantPassword = "etudiant123";
        
        String adminHash = encoder.encode(adminPassword);
        String formateurHash = encoder.encode(formateurPassword);
        String etudiantHash = encoder.encode(etudiantPassword);
        
        System.out.println("Password: " + adminPassword);
        System.out.println("Hash: " + adminHash);
        System.out.println();
        
        System.out.println("Password: " + formateurPassword);
        System.out.println("Hash: " + formateurHash);
        System.out.println();
        
        System.out.println("Password: " + etudiantPassword);
        System.out.println("Hash: " + etudiantHash);
        System.out.println();
        
        System.out.println("==============================================");
        System.out.println("  SQL pour mettre à jour la base de données");
        System.out.println("==============================================");
        System.out.println();
        
        System.out.println("UPDATE utilisateurs SET password = '" + adminHash + "' WHERE username = 'admin';");
        System.out.println("UPDATE utilisateurs SET password = '" + formateurHash + "' WHERE username = 'formateur';");
        System.out.println("UPDATE utilisateurs SET password = '" + etudiantHash + "' WHERE username = 'etudiant';");
        System.out.println();
        
        System.out.println("==============================================");
        System.out.println("  Vérification des hash");
        System.out.println("==============================================");
        System.out.println();
        
        // Vérifier que les hash fonctionnent
        System.out.println("Vérification admin123: " + encoder.matches(adminPassword, adminHash));
        System.out.println("Vérification formateur123: " + encoder.matches(formateurPassword, formateurHash));
        System.out.println("Vérification etudiant123: " + encoder.matches(etudiantPassword, etudiantHash));
    }
}
