package com.iit.training.controller.api;

import com.iit.training.dto.SeanceDTO;
import com.iit.training.service.SeanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/seances")
@CrossOrigin(origins = "http://localhost:4200")
public class SeanceApiController {
    
    @Autowired
    private SeanceService seanceService;
    
    @GetMapping
    public List<SeanceDTO> getAllSeances() {
        return seanceService.getAllSeancesDTO();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<SeanceDTO> getSeanceById(@PathVariable Long id) {
        Optional<SeanceDTO> seance = seanceService.getSeanceDTOById(id);
        return seance.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/cours/{coursCode}")
    public List<SeanceDTO> getSeancesByCours(@PathVariable String coursCode) {
        return seanceService.getSeancesByCoursDTO(coursCode);
    }
    
    @GetMapping("/formateur/{formateurId}")
    public List<SeanceDTO> getSeancesByFormateur(@PathVariable Long formateurId) {
        return seanceService.getSeancesByFormateurDTO(formateurId);
    }
    
    @PostMapping
    public ResponseEntity<?> createSeance(@RequestBody SeanceDTO seanceDTO) {
        try {
            SeanceDTO savedSeance = seanceService.saveSeanceDTO(seanceDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedSeance);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSeance(@PathVariable Long id, @RequestBody SeanceDTO seanceDTO) {
        try {
            SeanceDTO updatedSeance = seanceService.updateSeanceDTO(id, seanceDTO);
            return ResponseEntity.ok(updatedSeance);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeance(@PathVariable Long id) {
        try {
            seanceService.deleteSeance(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}