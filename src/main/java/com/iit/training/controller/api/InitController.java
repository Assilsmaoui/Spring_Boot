package com.iit.training.controller.api;

import com.iit.training.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur pour initialiser les utilisateurs de test
 */
@RestController
@RequestMapping("/api/init")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
public class InitController {

    @Autowired
    private UtilisateurService utilisateurService;

    /**
     * Endpoint pour créer manuellement les utilisateurs de test
     * GET /api/init/users
     */
    @GetMapping("/users")
    public ResponseEntity<?> initUsers() {
        try {
            utilisateurService.createDefaultUsers();
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Utilisateurs créés avec succès");
            response.put("users", new String[]{
                "admin / admin123 (ADMIN)",
                "formateur / formateur123 (FORMATEUR)",
                "etudiant / etudiant123 (ETUDIANT)"
            });
            response.put("success", true);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Erreur lors de la création: " + e.getMessage());
            response.put("success", false);
            return ResponseEntity.status(500).body(response);
        }
    }
}
