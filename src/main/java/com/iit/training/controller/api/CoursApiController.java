package com.iit.training.controller.api;

import com.iit.training.dto.CoursDTO;
import com.iit.training.dto.EtudiantDTO;
import com.iit.training.entity.Cours;
import com.iit.training.entity.Inscription;
import com.iit.training.service.CoursService;
import com.iit.training.service.InscriptionService;
import com.iit.training.service.EtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cours")
@CrossOrigin(origins = "http://localhost:4200")
public class CoursApiController {
    
    @Autowired
    private CoursService coursService;
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    // GET all cours (avec DTO)
    @GetMapping
    public List<CoursDTO> getAllCours() {
        return coursService.getAllCoursDTO();
    }
    
    // GET cours by code (avec DTO)
    @GetMapping("/{code}")
    public ResponseEntity<CoursDTO> getCoursByCode(@PathVariable String code) {
        Optional<CoursDTO> cours = coursService.getCoursDTOByCode(code);
        return cours.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    // CREATE cours (avec DTO)
    @PostMapping
    public ResponseEntity<?> createCours(@RequestBody CoursDTO coursDTO) {
        try {
            CoursDTO savedCours = coursService.saveCoursDTO(coursDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedCours);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // UPDATE cours (avec DTO)
    @PutMapping("/{code}")
    public ResponseEntity<?> updateCours(@PathVariable String code, @RequestBody CoursDTO coursDTO) {
        try {
            CoursDTO updatedCours = coursService.updateCoursDTO(code, coursDTO);
            return ResponseEntity.ok(updatedCours);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // DELETE cours
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> deleteCours(@PathVariable String code) {
        try {
            coursService.deleteCours(code);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // Recherche par titre (avec DTO)
    @GetMapping("/search")
    public List<CoursDTO> searchCours(@RequestParam String titre) {
        return coursService.searchCoursByTitreDTO(titre);
    }
    
    // GET cours by formateur (avec DTO)
    @GetMapping("/formateur/{formateurId}")
    public List<CoursDTO> getCoursByFormateur(@PathVariable Long formateurId) {
        return coursService.getCoursByFormateurDTO(formateurId);
    }
    
    // GET cours by specialite (avec DTO)
    @GetMapping("/specialite/{specialiteId}")
    public List<CoursDTO> getCoursBySpecialite(@PathVariable Long specialiteId) {
        return coursService.getCoursBySpecialiteDTO(specialiteId);
    }
    
    // Assigner formateur à un cours
    @PostMapping("/{code}/assigner-formateur/{formateurId}")
    public ResponseEntity<?> assignerFormateur(@PathVariable String code, @PathVariable Long formateurId) {
        try {
            Cours cours = coursService.assignerFormateur(code, formateurId);
            return ResponseEntity.ok(coursService.convertToDTO(cours));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Assigner spécialité à un cours
    @PostMapping("/{code}/assigner-specialite/{specialiteId}")
    public ResponseEntity<?> assignerSpecialite(@PathVariable String code, @PathVariable Long specialiteId) {
        try {
            Cours cours = coursService.assignerSpecialite(code, specialiteId);
            return ResponseEntity.ok(coursService.convertToDTO(cours));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // GET étudiants inscrits dans un cours
    @GetMapping("/{code}/etudiants")
    public ResponseEntity<List<EtudiantDTO>> getEtudiantsInscrits(@PathVariable String code) {
        List<Inscription> inscriptions = inscriptionService.getInscriptionsByCours(code);
        List<EtudiantDTO> etudiants = inscriptions.stream()
            .map(i -> etudiantService.convertToDTO(i.getEtudiant()))
            .collect(Collectors.toList());
        return ResponseEntity.ok(etudiants);
    }
}