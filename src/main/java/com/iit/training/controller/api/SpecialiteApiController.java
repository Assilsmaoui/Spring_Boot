package com.iit.training.controller.api;

import com.iit.training.dto.SpecialiteDTO;
import com.iit.training.service.SpecialiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/specialites")
@CrossOrigin(origins = "http://localhost:4200")
public class SpecialiteApiController {
    
    @Autowired
    private SpecialiteService specialiteService;
    
    @GetMapping
    public List<SpecialiteDTO> getAllSpecialites() {
        return specialiteService.getAllSpecialitesDTO();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SpecialiteDTO> getSpecialiteById(@PathVariable Long id) {
        Optional<SpecialiteDTO> specialite = specialiteService.getSpecialiteDTOById(id);
        return specialite.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createSpecialite(@RequestBody SpecialiteDTO specialiteDTO) {
        try {
            SpecialiteDTO savedSpecialite = specialiteService.saveSpecialiteDTO(specialiteDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSpecialite);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSpecialite(@PathVariable Long id, @RequestBody SpecialiteDTO specialiteDTO) {
        try {
            SpecialiteDTO updatedSpecialite = specialiteService.updateSpecialiteDTO(id, specialiteDTO);
            return ResponseEntity.ok(updatedSpecialite);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSpecialite(@PathVariable Long id) {
        try {
            specialiteService.deleteSpecialite(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/search")
    public List<SpecialiteDTO> searchSpecialites(@RequestParam String nom) {
        return specialiteService.searchSpecialitesByNomDTO(nom);
    }
}