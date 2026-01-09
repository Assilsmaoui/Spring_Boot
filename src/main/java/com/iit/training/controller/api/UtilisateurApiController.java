// com.ilt.training.controller.api.UtilisateurApiController.java
package com.iit.training.controller.api;

import com.iit.training.dto.*;
import com.iit.training.entity.Role;
import com.iit.training.entity.Utilisateur;
import com.iit.training.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/utilisateurs")
public class UtilisateurApiController {
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    // ==================== ENDPOINTS PUBLICS ====================
    
    /**
     * Authentification d'un utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Cette méthode est gérée par Spring Security
            // On retourne juste un message de succès
            AuthResponse response = new AuthResponse();
            response.setMessage("Authentification réussie");
            response.setSuccess(true);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(null, null, null, null, "Échec d'authentification", false));
        }
    }
    
    /**
     * Récupérer le profil de l'utilisateur connecté
     */
    @GetMapping("/me")
    public ResponseEntity<UtilisateurDTO> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return utilisateurService.getUserByUsername(username)
            .map(this::convertToDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * Mettre à jour le profil de l'utilisateur connecté
     */
    @PutMapping("/me")
    public ResponseEntity<UtilisateurDTO> updateCurrentUser(@Valid @RequestBody UpdateUtilisateurRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return utilisateurService.getUserByUsername(username)
            .map(user -> {
                updateUserFromRequest(user, request);
                Utilisateur updated = utilisateurService.updateUser(user.getId(), user);
                return ResponseEntity.ok(convertToDTO(updated));
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * Changer le mot de passe de l'utilisateur connecté
     */
    @PutMapping("/me/change-password")
    public ResponseEntity<?> changeCurrentUserPassword(@RequestBody PasswordChangeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest().body("Les mots de passe ne correspondent pas");
        }
        
        return utilisateurService.getUserByUsername(username)
            .map(user -> {
                utilisateurService.changePassword(user.getId(), request.getNewPassword());
                return ResponseEntity.ok().body("Mot de passe changé avec succès");
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    // ==================== ENDPOINTS ADMIN ====================
    
    /**
     * Récupérer tous les utilisateurs (Admin seulement)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UtilisateurDTO>> getAllUtilisateurs() {
        List<Utilisateur> utilisateurs = utilisateurService.getAllUsers();
        List<UtilisateurDTO> dtos = utilisateurs.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    /**
     * Récupérer un utilisateur par ID (Admin seulement)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UtilisateurDTO> getUtilisateurById(@PathVariable Long id) {
        return utilisateurService.getUserById(id)
            .map(this::convertToDTO)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * Créer un nouvel utilisateur (Admin seulement)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UtilisateurDTO> createUtilisateur(@Valid @RequestBody CreateUtilisateurRequest request) {
        // Vérifier si l'username existe déjà
        if (utilisateurService.usernameExists(request.getUsername())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(null);
        }
        
        // Vérifier si l'email existe déjà
        if (utilisateurService.emailExists(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(null);
        }
        
        // Créer l'utilisateur
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setUsername(request.getUsername());
        utilisateur.setPassword(request.getPassword()); // Serra encodé dans le service
        utilisateur.setEmail(request.getEmail());
        utilisateur.setRole(request.getRole());
        utilisateur.setEnabled(true);
        
        Utilisateur created = utilisateurService.createUser(utilisateur);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(convertToDTO(created));
    }
    
    /**
     * Mettre à jour un utilisateur (Admin seulement)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UtilisateurDTO> updateUtilisateur(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUtilisateurRequest request) {
        
        return utilisateurService.getUserById(id)
            .map(user -> {
                updateUserFromRequest(user, request);
                Utilisateur updated = utilisateurService.updateUser(id, user);
                return ResponseEntity.ok(convertToDTO(updated));
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * Supprimer un utilisateur (Admin seulement)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUtilisateur(@PathVariable Long id) {
        if (utilisateurService.getUserById(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        
        utilisateurService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Activer/désactiver un utilisateur (Admin seulement)
     */
    @PatchMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UtilisateurDTO> toggleUserStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled) {
        
        return utilisateurService.getUserById(id)
            .map(user -> {
                utilisateurService.toggleUserStatus(id, enabled);
                user.setEnabled(enabled);
                return ResponseEntity.ok(convertToDTO(user));
            })
            .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }
    
    /**
     * Récupérer les utilisateurs par rôle (Admin seulement)
     */
    @GetMapping("/role/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UtilisateurDTO>> getUtilisateursByRole(@PathVariable String role) {
        try {
            Role roleEnum = Role.valueOf(role.toUpperCase());
            List<Utilisateur> utilisateurs = utilisateurService.getUsersByRole(roleEnum);
            List<UtilisateurDTO> dtos = utilisateurs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Rechercher des utilisateurs (Admin seulement)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UtilisateurDTO>> searchUtilisateurs(@RequestParam String keyword) {
        List<Utilisateur> utilisateurs = utilisateurService.searchUsers(keyword);
        List<UtilisateurDTO> dtos = utilisateurs.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }
    
    /**
     * Statistiques des utilisateurs (Admin seulement)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getStatistics() {
        long totalUsers = utilisateurService.getTotalUsers();
        long activeUsers = utilisateurService.getActiveUsersCount();
        long inactiveUsers = utilisateurService.getInactiveUsersCount();
        long adminCount = utilisateurService.countUsersByRole(Role.ADMIN);
        long formateurCount = utilisateurService.countUsersByRole(Role.FORMATEUR);
        long etudiantCount = utilisateurService.countUsersByRole(Role.ETUDIANT);
        
        UserStatistics stats = new UserStatistics();
        stats.setTotalUsers(totalUsers);
        stats.setActiveUsers(activeUsers);
        stats.setInactiveUsers(inactiveUsers);
        stats.setAdminCount(adminCount);
        stats.setFormateurCount(formateurCount);
        stats.setEtudiantCount(etudiantCount);
        
        return ResponseEntity.ok(stats);
    }
    
    // ==================== MÉTHODES UTILITAIRES ====================
    
    /**
     * Convertir une entité Utilisateur en DTO
     */
    private UtilisateurDTO convertToDTO(Utilisateur utilisateur) {
        return new UtilisateurDTO(
            utilisateur.getId(),
            utilisateur.getUsername(),
            utilisateur.getEmail(),
            utilisateur.getRole(),
            utilisateur.isEnabled(),
            utilisateur.getCreatedAt()
        );
    }
    
    /**
     * Mettre à jour un utilisateur à partir d'une requête
     */
    private void updateUserFromRequest(Utilisateur utilisateur, UpdateUtilisateurRequest request) {
        if (request.getUsername() != null) {
            utilisateur.setUsername(request.getUsername());
        }
        if (request.getEmail() != null) {
            utilisateur.setEmail(request.getEmail());
        }
        if (request.getRole() != null) {
            utilisateur.setRole(request.getRole());
        }
        if (request.getEnabled() != null) {
            utilisateur.setEnabled(request.getEnabled());
        }
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            // Le mot de passe sera encodé dans le service
            utilisateur.setPassword(request.getPassword());
        }
    }
    
    // ==================== CLASSES INTERNES ====================
    
    /**
     * DTO pour le changement de mot de passe
     */
    public static class PasswordChangeRequest {
        private String newPassword;
        private String confirmPassword;
        
        // Getters et Setters
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }
    
    /**
     * DTO pour les statistiques d'utilisateurs
     */
    public static class UserStatistics {
        private long totalUsers;
        private long activeUsers;
        private long inactiveUsers;
        private long adminCount;
        private long formateurCount;
        private long etudiantCount;
        
        // Getters et Setters
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        
        public long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(long activeUsers) { this.activeUsers = activeUsers; }
        
        public long getInactiveUsers() { return inactiveUsers; }
        public void setInactiveUsers(long inactiveUsers) { this.inactiveUsers = inactiveUsers; }
        
        public long getAdminCount() { return adminCount; }
        public void setAdminCount(long adminCount) { this.adminCount = adminCount; }
        
        public long getFormateurCount() { return formateurCount; }
        public void setFormateurCount(long formateurCount) { this.formateurCount = formateurCount; }
        
        public long getEtudiantCount() { return etudiantCount; }
        public void setEtudiantCount(long etudiantCount) { this.etudiantCount = etudiantCount; }
    }
}