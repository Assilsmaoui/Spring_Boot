package com.iit.training.controller.web;

import com.iit.training.dto.SpecialiteDTO;
import com.iit.training.entity.Specialite;
import com.iit.training.service.SpecialiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/specialites")
public class SpecialiteController {
    
    @Autowired
    private SpecialiteService specialiteService;
    
    @GetMapping
    public String listeSpecialites(Model model) {
        model.addAttribute("title", "Spécialités");
        model.addAttribute("activePage", "specialites");
        model.addAttribute("specialites", specialiteService.getAllSpecialitesDTO());
        model.addAttribute("specialite", new SpecialiteDTO());
        return "admin/layout";
    }
    
    @PostMapping("/ajouter")
    public String ajouterSpecialite(@ModelAttribute SpecialiteDTO specialiteDTO) {
        try {
            specialiteService.saveSpecialiteDTO(specialiteDTO);
            return "redirect:/admin/specialites?success=ajout";
        } catch (RuntimeException e) {
            return "redirect:/admin/specialites?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/modifier/{id}")
    public String modifierSpecialiteForm(@PathVariable Long id, Model model) {
        model.addAttribute("title", "Modifier la Spécialité");
        model.addAttribute("activePage", "update-specialite");
        model.addAttribute("specialites", specialiteService.getAllSpecialitesDTO());
        model.addAttribute("specialite", specialiteService.getSpecialiteDTOById(id)
                .orElse(new SpecialiteDTO()));
        return "admin/layout";
    }
    
    @PostMapping("/modifier/{id}")
    public String modifierSpecialite(@PathVariable Long id, @ModelAttribute SpecialiteDTO specialiteDTO) {
        try {
            specialiteDTO.setId(id);
            specialiteService.updateSpecialiteDTO(id, specialiteDTO);
            return "redirect:/admin/specialites?success=modification";
        } catch (RuntimeException e) {
            return "redirect:/admin/specialites?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/supprimer/{id}")
    public String supprimerSpecialite(@PathVariable Long id) {
        try {
            specialiteService.deleteSpecialite(id);
            return "redirect:/admin/specialites?success=suppression";
        } catch (RuntimeException e) {
            return "redirect:/admin/specialites?error=" + e.getMessage();
        }
    }
}