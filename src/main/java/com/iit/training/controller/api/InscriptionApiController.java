package com.iit.training.controller.api;

import com.iit.training.dto.InscriptionDTO;
import com.iit.training.service.InscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/inscriptions")
@CrossOrigin(origins = "http://localhost:4200")
public class InscriptionApiController {
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @GetMapping
    public List<InscriptionDTO> getAllInscriptions() {
        return inscriptionService.getAllInscriptionsDTO();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<InscriptionDTO> getInscriptionById(@PathVariable Long id) {
        Optional<InscriptionDTO> inscription = inscriptionService.getInscriptionDTOById(id);
        return inscription.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createInscription(@RequestBody InscriptionDTO inscriptionDTO) {
        try {
            InscriptionDTO savedInscription = inscriptionService.saveInscriptionDTO(inscriptionDTO);
            return ResponseEntity.ok(savedInscription);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInscription(@PathVariable Long id, @RequestBody InscriptionDTO inscriptionDTO) {
        try {
            InscriptionDTO updatedInscription = inscriptionService.updateInscriptionDTO(id, inscriptionDTO);
            return ResponseEntity.ok(updatedInscription);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInscription(@PathVariable Long id) {
        try {
            inscriptionService.deleteInscription(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public List<InscriptionDTO> getInscriptionsByEtudiant(@PathVariable Long etudiantId) {
        return inscriptionService.getInscriptionsByEtudiantDTO(etudiantId);
    }
    
    @GetMapping("/cours/{coursCode}")
    public List<InscriptionDTO> getInscriptionsByCours(@PathVariable String coursCode) {
        return inscriptionService.getInscriptionsByCoursDTO(coursCode);
    }
    
    // CORRECTION: Remplacer les champs anonymes inutilisés par une méthode propre
    @GetMapping("/statistiques")
    public Map<String, Object> getStatistiques() {
        List<InscriptionDTO> inscriptions = inscriptionService.getAllInscriptionsDTO();
        
        long total = inscriptions.size();
        long confirmees = inscriptions.stream()
                .filter(i -> i.getStatut() == com.iit.training.entity.Inscription.StatutInscription.CONFIRMEE)
                .count();
        long enAttente = inscriptions.stream()
                .filter(i -> i.getStatut() == com.iit.training.entity.Inscription.StatutInscription.EN_ATTENTE)
                .count();
        
        return Map.of(
            "total", total,
            "confirmees", confirmees,
            "enAttente", enAttente
        );
    }
}