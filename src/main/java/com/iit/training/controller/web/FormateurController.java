package com.iit.training.controller.web;

import com.iit.training.dto.FormateurDTO;
import com.iit.training.service.FormateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/formateurs")
public class FormateurController {
    
    @Autowired
    private FormateurService formateurService;
    
    @GetMapping
    public String listeFormateurs(Model model) {
        try {
            model.addAttribute("title", "Formateurs");
            model.addAttribute("activePage", "formateurs");
            model.addAttribute("formateurs", formateurService.getAllFormateurs());
            model.addAttribute("formateur", new FormateurDTO());
            return "admin/formateurs";
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors du chargement: " + e.getMessage());
            return "admin/formateurs";
        }
    }
    
    @PostMapping("/ajouter")
    public String ajouterFormateur(@ModelAttribute FormateurDTO formateurDTO, 
                                  RedirectAttributes redirectAttributes) {
        try {
            formateurService.saveFormateur(formateurDTO);
            redirectAttributes.addFlashAttribute("success", "ajout");
            return "redirect:/admin/formateurs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'ajout: " + e.getMessage());
            return "redirect:/admin/formateurs";
        }
    }
    
    @GetMapping("/modifier/{id}")
    public String modifierFormateurForm(@PathVariable Long id, Model model) {
        try {
            FormateurDTO formateur = formateurService.getFormateurById(id)
                    .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec ID: " + id));
            
            model.addAttribute("title", "Modifier Formateur");
            model.addAttribute("activePage", "modifier-formateur");
            model.addAttribute("formateur", formateur);
            
            return "admin/modifier-formateur";
            
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors du chargement: " + e.getMessage());
            return "redirect:/admin/formateurs";
        }
    }
    
    @PostMapping("/modifier/{id}")
    public String modifierFormateur(@PathVariable Long id, 
                                   @ModelAttribute FormateurDTO formateurDTO,
                                   RedirectAttributes redirectAttributes) {
        try {
            System.out.println("DEBUG: Modification du formateur ID: " + id);
            
            formateurService.updateFormateur(id, formateurDTO);
            redirectAttributes.addFlashAttribute("success", "modification");
            
            return "redirect:/admin/formateurs";
            
        } catch (Exception e) {
            System.err.println("DEBUG: Erreur lors de la sauvegarde: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/admin/formateurs";
        }
    }
    
    @GetMapping("/supprimer/{id}")
    public String supprimerFormateur(@PathVariable Long id, 
                                    RedirectAttributes redirectAttributes) {
        try {
            formateurService.deleteFormateur(id);
            redirectAttributes.addFlashAttribute("success", "suppression");
            return "redirect:/admin/formateurs";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/admin/formateurs";
        }
    }
}