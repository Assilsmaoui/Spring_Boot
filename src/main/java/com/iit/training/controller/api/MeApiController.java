package com.iit.training.controller.api;

import com.iit.training.dto.EtudiantDTO;
import com.iit.training.dto.FormateurDTO;
import com.iit.training.entity.Etudiant;
import com.iit.training.entity.Formateur;
import com.iit.training.service.EtudiantService;
import com.iit.training.service.FormateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/me")
@CrossOrigin(origins = "http://localhost:4200")
public class MeApiController {
    
    @Autowired
    private FormateurService formateurService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    /**
     * GET /api/me/formateur - résout le formateur lié à l'utilisateur connecté
     */
    @GetMapping("/formateur")
    @PreAuthorize("hasRole('FORMATEUR')")
    public ResponseEntity<FormateurDTO> getMyFormateur(Authentication auth) {
        String username = auth.getName();
        Optional<Formateur> formateur = formateurService.getFormateurByUsername(username);
        
        if (formateur.isEmpty()) {
            return ResponseEntity.status(404).build(); // Compte non lié
        }
        
        FormateurDTO dto = new FormateurDTO();
        Formateur f = formateur.get();
        dto.setId(f.getId());
        dto.setNom(f.getNom());
        dto.setSpecialite(f.getSpecialite());
        dto.setEmail(f.getEmail());
        dto.setDateCreation(f.getDateCreation());
        
        return ResponseEntity.ok(dto);
    }
    
    /**
     * GET /api/me/etudiant - résout l'étudiant lié à l'utilisateur connecté
     */
    @GetMapping("/etudiant")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<EtudiantDTO> getMyEtudiant(Authentication auth) {
        String username = auth.getName();
        Optional<Etudiant> etudiant = etudiantService.getEtudiantByUsername(username);
        
        if (etudiant.isEmpty()) {
            return ResponseEntity.status(404).build(); // Compte non lié
        }
        
        EtudiantDTO dto = etudiantService.convertToDTO(etudiant.get());
        return ResponseEntity.ok(dto);
    }
}
