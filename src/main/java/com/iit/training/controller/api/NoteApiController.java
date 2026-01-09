package com.iit.training.controller.api;

import com.iit.training.dto.NoteDTO;
import com.iit.training.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "http://localhost:4200")
public class NoteApiController {
    
    @Autowired
    private NoteService noteService;
    
    @GetMapping
    public List<NoteDTO> getAllNotes() {
        return noteService.getAllNotesDTO();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<NoteDTO> getNoteById(@PathVariable Long id) {
        Optional<NoteDTO> note = noteService.getNoteDTOById(id);
        return note.map(ResponseEntity::ok)
                  .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> createNote(@RequestBody NoteDTO noteDTO) {
        try {
            NoteDTO savedNote = noteService.saveNoteDTO(noteDTO);
            return ResponseEntity.ok(savedNote);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id, @RequestBody NoteDTO noteDTO) {
        try {
            NoteDTO updatedNote = noteService.updateNoteDTO(id, noteDTO);
            return ResponseEntity.ok(updatedNote);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        try {
            noteService.deleteNote(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/etudiant/{etudiantId}")
    public List<NoteDTO> getNotesByEtudiant(@PathVariable Long etudiantId) {
        return noteService.getNotesByEtudiantDTO(etudiantId);
    }
    
    @GetMapping("/cours/{coursCode}")
    public List<NoteDTO> getNotesByCours(@PathVariable String coursCode) {
        return noteService.getNotesByCoursDTO(coursCode);
    }
    
    // CORRECTION: Remplacer les champs anonymes inutilisés par une méthode propre
    @GetMapping("/statistiques/etudiant/{etudiantId}")
    public Map<String, Object> getStatistiquesEtudiant(@PathVariable Long etudiantId) {
        List<NoteDTO> notes = noteService.getNotesByEtudiantDTO(etudiantId);
        
        long totalNotes = notes.size();
        double moyenne = notes.stream()
                .mapToDouble(NoteDTO::getValeur)
                .average()
                .orElse(0.0);
        
        return Map.of(
            "totalNotes", totalNotes,
            "moyenne", Math.round(moyenne * 100.0) / 100.0
        );
    }
}