package com.iit.training.controller.web;

import com.iit.training.dto.NoteDTO;
import com.iit.training.service.NoteService;
import com.iit.training.service.EtudiantService;
import com.iit.training.service.CoursService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/notes")
public class NoteController {
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private CoursService coursService;
    
    @GetMapping
    public String listeNotes(Model model) {
        model.addAttribute("title", "Notes");
        model.addAttribute("activePage", "notes");
        
        // Charger les notes avec DTO
        model.addAttribute("notes", noteService.getAllNotesDTO());
        
        // Charger les étudiants et cours pour les formulaires
        model.addAttribute("etudiantsList", etudiantService.getAllEtudiants());
        model.addAttribute("coursList", coursService.getAllCours());
        
        // CORRECTION : Utiliser "note" au lieu de "noteDTO" pour correspondre au template
        model.addAttribute("note", new NoteDTO());

        return "admin/layout";
    }
    
    @PostMapping("/ajouter")
    public String ajouterNote(@ModelAttribute NoteDTO noteDTO,
                              RedirectAttributes redirectAttributes) {
        try {
            if (noteDTO.getDateEvaluation() == null) {
                noteDTO.setDateEvaluation(LocalDate.now());
            }
            noteService.saveNoteDTO(noteDTO);
            
            redirectAttributes.addFlashAttribute("success", "Note ajoutée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/notes";
    }
    
    @GetMapping("/modifier/{id}")
    public String modifierNoteForm(@PathVariable Long id, Model model) {
        model.addAttribute("title", "Modifier Note");
        model.addAttribute("activePage", "update-note");
        
        // Charger la note à modifier
        NoteDTO noteDTO = noteService.getNoteDTOById(id)
                .orElseThrow(() -> new RuntimeException("Note non trouvée avec l'id: " + id));
        
        model.addAttribute("note", noteDTO);

        // Charger les listes pour les sélecteurs (au cas où)
        model.addAttribute("etudiantsList", etudiantService.getAllEtudiants());
        model.addAttribute("coursList", coursService.getAllCours());

        return "admin/layout";
    }
    
    @PostMapping("/modifier/{id}")
    public String modifierNote(@PathVariable Long id,
                               @ModelAttribute NoteDTO noteDTO,
                               RedirectAttributes redirectAttributes) {
        try {
            noteDTO.setId(id);
            noteService.updateNoteDTO(id, noteDTO);
            redirectAttributes.addFlashAttribute("success", "Note modifiée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/notes";
    }
    
    @GetMapping("/supprimer/{id}")
    public String supprimerNote(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            noteService.deleteNote(id);
            redirectAttributes.addFlashAttribute("success", "Note supprimée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/notes";
    }
    
    // Recherche par étudiant
    @GetMapping("/rechercher/etudiant")
    public String rechercherParEtudiant(@RequestParam Long etudiantId, Model model) {
        model.addAttribute("title", "Notes par Étudiant");
        model.addAttribute("activePage", "notes");
        
        model.addAttribute("notes", noteService.getNotesByEtudiantDTO(etudiantId));
        model.addAttribute("etudiantsList", etudiantService.getAllEtudiants());
        model.addAttribute("coursList", coursService.getAllCours());
        
        // CORRECTION : Utiliser "note" au lieu de "noteDTO"
        model.addAttribute("note", new NoteDTO());
        
        return "admin/layout";
    }
    
    // Recherche par cours
    @GetMapping("/rechercher/cours")
    public String rechercherParCours(@RequestParam String coursCode, Model model) {
        model.addAttribute("title", "Notes par Cours");
        model.addAttribute("activePage", "notes");
        
        model.addAttribute("notes", noteService.getNotesByCoursDTO(coursCode));
        model.addAttribute("etudiantsList", etudiantService.getAllEtudiants());
        model.addAttribute("coursList", coursService.getAllCours());
        
        // CORRECTION : Utiliser "note" au lieu de "noteDTO"
        model.addAttribute("note", new NoteDTO());
        
        return "admin/layout";
    }
}