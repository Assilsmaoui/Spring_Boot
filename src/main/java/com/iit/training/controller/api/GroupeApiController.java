package com.iit.training.controller.api;

import com.iit.training.entity.Groupe;
import com.iit.training.entity.Cours;
import com.iit.training.dto.GroupeDTO;
import com.iit.training.service.GroupeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/groupes")
@CrossOrigin(origins = "http://localhost:4200")
public class GroupeApiController {
    
    @Autowired
    private GroupeService groupeService;
    
    @GetMapping
    public ResponseEntity<List<GroupeDTO>> getAllGroupes() {
        List<GroupeDTO> groupes = groupeService.getAllGroupesDTO();
        return ResponseEntity.ok(groupes);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<GroupeDTO> getGroupeById(@PathVariable Long id) {
        return groupeService.getGroupeDTOById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createGroupe(@RequestBody GroupeDTO groupeDTO) {
        try {
            GroupeDTO savedGroupe = groupeService.saveGroupeDTO(groupeDTO);
            return ResponseEntity.ok(savedGroupe);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateGroupe(@PathVariable Long id, @RequestBody GroupeDTO groupeDTO) {
        try {
            GroupeDTO updatedGroupe = groupeService.updateGroupeDTO(id, groupeDTO);
            return ResponseEntity.ok(updatedGroupe);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroupe(@PathVariable Long id) {
        try {
            groupeService.deleteGroupe(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/nom/{nom}")
    public ResponseEntity<GroupeDTO> getGroupeByNom(@PathVariable String nom) {
        return groupeService.getGroupeByNom(nom)
                .map(groupe -> ResponseEntity.ok(groupeService.convertToDTO(groupe)))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/cours/{coursCode}")
    public ResponseEntity<List<GroupeDTO>> getGroupesByCours(@PathVariable String coursCode) {
        List<GroupeDTO> groupes = groupeService.getGroupesByCours(coursCode)
                .stream()
                .map(groupeService::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(groupes);
    }
    
    // CORRECTION: Endpoints pour gérer la relation Many-to-Many avec Cours
    @PostMapping("/{groupeId}/cours/{coursCode}")
    public ResponseEntity<?> addCoursToGroupe(@PathVariable Long groupeId, @PathVariable String coursCode) {
        try {
            Groupe groupe = groupeService.addCoursToGroupe(groupeId, coursCode);
            return ResponseEntity.ok(groupeService.convertToDTO(groupe));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{groupeId}/cours/{coursCode}")
    public ResponseEntity<?> removeCoursFromGroupe(@PathVariable Long groupeId, @PathVariable String coursCode) {
        try {
            Groupe groupe = groupeService.removeCoursFromGroupe(groupeId, coursCode);
            return ResponseEntity.ok(groupeService.convertToDTO(groupe));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/{groupeId}/cours")
    public ResponseEntity<List<Cours>> getCoursByGroupe(@PathVariable Long groupeId) {
        try {
            List<Cours> cours = groupeService.getCoursByGroupe(groupeId);
            return ResponseEntity.ok(cours);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}