package com.iit.training.controller.api;

import com.iit.training.dto.FormateurDTO;
import com.iit.training.service.FormateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/formateurs")
@CrossOrigin(origins = "http://localhost:4200")
public class FormateurApiController {
    
    @Autowired
    private FormateurService formateurService;
    
    // GET all formateurs (avec DTO)
    @GetMapping
    public ResponseEntity<List<FormateurDTO>> getAllFormateurs() {
        try {
            List<FormateurDTO> formateurs = formateurService.getAllFormateurs();
            return ResponseEntity.ok(formateurs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // GET formateur by ID (avec DTO)
    @GetMapping("/{id}")
    public ResponseEntity<FormateurDTO> getFormateurById(@PathVariable Long id) {
        try {
            Optional<FormateurDTO> formateur = formateurService.getFormateurById(id);
            return formateur.map(ResponseEntity::ok)
                           .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // CREATE formateur (avec DTO)
    @PostMapping
    public ResponseEntity<?> createFormateur(@RequestBody FormateurDTO formateurDTO) {
        try {
            FormateurDTO savedFormateur = formateurService.saveFormateur(formateurDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedFormateur);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body("Erreur interne du serveur");
        }
    }
    
    // UPDATE formateur (avec DTO)
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFormateur(@PathVariable Long id, @RequestBody FormateurDTO formateurDTO) {
        try {
            FormateurDTO updatedFormateur = formateurService.updateFormateur(id, formateurDTO);
            return ResponseEntity.ok(updatedFormateur);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                               .body("Erreur interne du serveur");
        }
    }
    
    // DELETE formateur
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFormateur(@PathVariable Long id) {
        try {
            formateurService.deleteFormateur(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Recherche par spécialité (avec DTO)
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<FormateurDTO>> getFormateursBySpecialite(@PathVariable String specialite) {
        try {
            List<FormateurDTO> formateurs = formateurService.getFormateursBySpecialiteDTO(specialite);
            return ResponseEntity.ok(formateurs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Recherche par nom (avec DTO)
    @GetMapping("/search")
    public ResponseEntity<List<FormateurDTO>> searchFormateurs(@RequestParam String nom) {
        try {
            List<FormateurDTO> formateurs = formateurService.searchFormateursByNomDTO(nom);
            return ResponseEntity.ok(formateurs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}