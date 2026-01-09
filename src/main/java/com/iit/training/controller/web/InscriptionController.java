package com.iit.training.controller.web;

import com.iit.training.service.InscriptionService;
import com.iit.training.service.EtudiantService;
import com.iit.training.service.CoursService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/inscriptions")
public class InscriptionController {
    
    @Autowired
    private InscriptionService inscriptionService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private CoursService coursService;
    
    @GetMapping
    public String listeInscriptions(Model model) {
        model.addAttribute("title", "Inscriptions");
        model.addAttribute("activePage", "inscriptions");
        
        // Charger les inscriptions
        model.addAttribute("inscriptions", inscriptionService.getAllInscriptionsDTO());
        
        // Charger les étudiants et cours
        model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        model.addAttribute("cours", coursService.getAllCours());
        
        return "admin/inscriptions";
    }
    
    @PostMapping("/ajouter")
    public String ajouterInscription(@RequestParam Long etudiantId,
                                     @RequestParam String coursCode,
                                     RedirectAttributes redirectAttributes) {
        try {
            // CORRECTION : Utiliser la méthode dédiée
            inscriptionService.createInscription(etudiantId, coursCode);
            
            redirectAttributes.addFlashAttribute("success", "Inscription ajoutée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/inscriptions";
    }
    
    @GetMapping("/confirmer/{id}")
    public String confirmerInscription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.confirmerInscription(id);
            redirectAttributes.addFlashAttribute("success", "Inscription confirmée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/inscriptions";
    }
    
    @GetMapping("/annuler/{id}")
    public String annulerInscription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.annulerInscription(id);
            redirectAttributes.addFlashAttribute("success", "Inscription annulée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/inscriptions";
    }
    
    @GetMapping("/supprimer/{id}")
    public String supprimerInscription(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            inscriptionService.deleteInscription(id);
            redirectAttributes.addFlashAttribute("success", "Inscription supprimée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/inscriptions";
    }
}