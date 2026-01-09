package com.iit.training.controller.web;

import com.iit.training.dto.CoursDTO;
import com.iit.training.service.CoursService;
import com.iit.training.service.FormateurService;
import com.iit.training.service.SpecialiteService;
import com.iit.training.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/cours")
public class CoursController {

    @Autowired
    private CoursService coursService;

    @Autowired
    private FormateurService formateurService;

    @Autowired
    private SpecialiteService specialiteService;
    
    @Autowired
    private NoteService noteService;

    // --- PAGE PRINCIPALE DES COURS ---
    @GetMapping
    public String listeCours(Model model) {
        model.addAttribute("title", "Gestion des Cours");
        model.addAttribute("activePage", "cours");
        
        List<CoursDTO> coursList = coursService.getAllCoursDTO();
        model.addAttribute("coursList", coursList);
        
        // Calcul des statistiques
        int totalCours = coursList.size();
        int totalInscriptions = coursList.stream()
            .mapToInt(c -> coursService.getNombreInscriptionsByCours(c.getCode()))
            .sum();
        double coefficientMoyen = coursList.stream()
            .mapToInt(CoursDTO::getCoefficient)
            .average().orElse(0);
        int inscriptionsMoyen = totalCours > 0 ? totalInscriptions / totalCours : 0;
        
        model.addAttribute("totalCours", totalCours);
        model.addAttribute("totalInscriptions", totalInscriptions);
        model.addAttribute("coefficientMoyen", String.format("%.1f", coefficientMoyen));
        model.addAttribute("inscriptionsMoyen", inscriptionsMoyen);
        
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("specialitesList", specialiteService.getAllSpecialites());
        
        return "admin/layout";
    }

    // --- PAGE D'AJOUT DE COURS (Avec tabs) ---
    @GetMapping("/ajouter")
    public String ajouterCoursForm(Model model) {
        model.addAttribute("title", "Ajouter un Nouveau Cours");
        model.addAttribute("activePage", "ajouter-cours");
        model.addAttribute("cours", new CoursDTO());
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("specialitesList", specialiteService.getAllSpecialites());
        return "admin/layout";
    }

    // --- TRAITEMENT AJOUT COURS ---
    @PostMapping("/ajouter")
    public String ajouterCours(@ModelAttribute CoursDTO coursDTO) {
        try {
            coursService.saveCoursDTO(coursDTO);
            return "redirect:/admin/cours?success=ajout";
        } catch (RuntimeException e) {
            return "redirect:/admin/cours/ajouter?error=" + e.getMessage();
        }
    }

    // --- PAGE MODIFICATION COURS ---
    @GetMapping("/modifier/{code}")
    public String modifierCoursForm(@PathVariable String code, Model model) {
        model.addAttribute("title", "Modifier le Cours");
        model.addAttribute("activePage", "modifier-cours");
        model.addAttribute("cours", coursService.getCoursDTOByCode(code).orElse(new CoursDTO()));
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("specialitesList", specialiteService.getAllSpecialites());
        return "admin/layout";
    }

    // --- TRAITEMENT MODIFICATION ---
    @PostMapping("/modifier/{code}")
    public String modifierCours(@PathVariable String code, @ModelAttribute CoursDTO coursDTO) {
        try {
            coursService.updateCoursDTO(code, coursDTO);
            return "redirect:/admin/cours?success=modification";
        } catch (RuntimeException e) {
            return "redirect:/admin/cours/modifier/" + code + "?error=" + e.getMessage();
        }
    }

    // --- SUPPRESSION ---
    @GetMapping("/supprimer/{code}")
    public String supprimerCours(@PathVariable String code) {
        try {
            coursService.deleteCours(code);
            return "redirect:/admin/cours?success=suppression";
        } catch (RuntimeException e) {
            return "redirect:/admin/cours?error=" + e.getMessage();
        }
    }

    // --- RECHERCHE ---
    @GetMapping("/rechercher")
    public String rechercherCours(@RequestParam String titre, Model model) {
        model.addAttribute("title", "Résultats de Recherche");
        model.addAttribute("activePage", "cours");
        model.addAttribute("recherche", titre);
        model.addAttribute("coursList", coursService.searchCoursByTitreDTO(titre));
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("specialitesList", specialiteService.getAllSpecialites());
        return "admin/layout";
    }
    
    // --- STATISTIQUES ---
    @GetMapping("/{code}/taux-reussite")
    @ResponseBody
    public Double getTauxReussiteCours(@PathVariable String code) {
        return noteService.calculerTauxReussiteCours(code);
    }
}