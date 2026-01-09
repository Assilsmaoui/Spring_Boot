package com.iit.training.controller.api;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.iit.training.dto.EtudiantDTO;
import com.iit.training.entity.Etudiant;
import com.iit.training.service.EtudiantService;
import com.iit.training.service.PDFBulletinService;

@RestController
@RequestMapping("/api/etudiants")
@CrossOrigin(origins = "http://localhost:4200")
public class EtudiantApiController {
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private PDFBulletinService pdfBulletinService;
    
    @GetMapping
    public List<EtudiantDTO> getAllEtudiants() {
        return etudiantService.getAllEtudiantsDTO();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<EtudiantDTO> getEtudiantById(@PathVariable Long id) {
        Optional<EtudiantDTO> etudiant = etudiantService.getEtudiantDTOById(id);
        return etudiant.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    // GET étudiant by matricule 
    @GetMapping("/matricule/{matricule}")
    public ResponseEntity<EtudiantDTO> getEtudiantByMatricule(@PathVariable String matricule) {
        Optional<Etudiant> etudiant = etudiantService.getEtudiantByMatricule(matricule);
        return etudiant.map(e -> ResponseEntity.ok(etudiantService.convertToDTO(e)))
                       .orElse(ResponseEntity.notFound().build());
    }
    
    // CREATE étudiant 
    @PostMapping
    public ResponseEntity<?> createEtudiant(@RequestBody EtudiantDTO etudiantDTO) {
        try {
            EtudiantDTO savedEtudiant = etudiantService.saveEtudiantDTO(etudiantDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedEtudiant);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // UPDATE étudiant 
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEtudiant(@PathVariable Long id, @RequestBody EtudiantDTO etudiantDTO) {
        try {
            EtudiantDTO updatedEtudiant = etudiantService.updateEtudiantDTO(id, etudiantDTO);
            return ResponseEntity.ok(updatedEtudiant);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // DELETE étudiant
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEtudiant(@PathVariable Long id) {
        try {
            etudiantService.deleteEtudiant(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Recherche par nom (avec DTO)
    @GetMapping("/search")
    public List<EtudiantDTO> searchEtudiants(@RequestParam String nom) {
        return etudiantService.searchEtudiantsByNomDTO(nom);
    }
    
    // Générer bulletin PDF pour un étudiant
    @GetMapping("/{id}/bulletin")
    public ResponseEntity<byte[]> generateBulletinPDF(@PathVariable Long id) {
        try {
            byte[] pdfContent = pdfBulletinService.generateBulletinPDF(id);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "bulletin_" + id + ".pdf");
            headers.setContentLength(pdfContent.length);
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfContent);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}