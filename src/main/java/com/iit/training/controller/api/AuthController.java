package com.iit.training.controller.api;

import com.iit.training.dto.AuthResponse;
import com.iit.training.dto.LoginRequest;
import com.iit.training.entity.Utilisateur;
import com.iit.training.security.JwtUtil;
import com.iit.training.service.UtilisateurService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST pour l'authentification JWT
 * Endpoint principal: POST /api/login
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:4201"})
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UtilisateurService utilisateurService;

    /**
     * Endpoint de connexion pour Angular
     * POST /api/login
     * 
     * @param loginRequest contient username et password
     * @return JWT token et informations utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Authentifier l'utilisateur avec Spring Security
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.getUsername(),
                    loginRequest.getPassword()
                )
            );

            // Récupérer les informations de l'utilisateur
            Utilisateur utilisateur = utilisateurService.getUserByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            // Vérifier si l'utilisateur est activé
            if (!utilisateur.isEnabled()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new AuthResponse(
                        null, null, null, null,
                        "Compte désactivé",
                        false
                    ));
            }

            // Générer le token JWT
            String token = jwtUtil.generateToken(
                utilisateur.getUsername(),
                List.of(utilisateur.getRole().name())
            );

            // Construire la réponse
            AuthResponse response = new AuthResponse(
                utilisateur.getUsername(),
                utilisateur.getEmail(),
                utilisateur.getRole().name(),
                token,
                "Authentification réussie",
                true
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Nom d'utilisateur ou mot de passe incorrect",
                    false
                ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Erreur lors de l'authentification: " + e.getMessage(),
                    false
                ));
        }
    }

    /**
     * Endpoint pour vérifier si le token est valide
     * GET /api/validate-token
     */
    @GetMapping("/validate-token")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                boolean isValid = jwtUtil.validateToken(token);
                
                if (isValid) {
                    String username = jwtUtil.extractUsername(token);
                    List<String> roles = jwtUtil.extractRoles(token);
                    
                    return ResponseEntity.ok()
                        .body(new AuthResponse(
                            username,
                            null,
                            roles.isEmpty() ? null : roles.get(0),
                            token,
                            "Token valide",
                            true
                        ));
                }
            }
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Token invalide ou expiré",
                    false
                ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Erreur lors de la validation du token",
                    false
                ));
        }
    }

    /**
     * Endpoint pour obtenir les informations de l'utilisateur connecté
     * GET /api/me
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);
                
                Utilisateur utilisateur = utilisateurService.getUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
                
                return ResponseEntity.ok()
                    .body(new AuthResponse(
                        utilisateur.getUsername(),
                        utilisateur.getEmail(),
                        utilisateur.getRole().name(),
                        token,
                        "Utilisateur trouvé",
                        true
                    ));
            }
            
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Token manquant",
                    false
                ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new AuthResponse(
                    null, null, null, null,
                    "Erreur lors de la récupération des informations utilisateur",
                    false
                ));
        }
    }
}
