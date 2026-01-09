package com.iit.training.controller.web;

import com.iit.training.dto.SeanceDTO;
import com.iit.training.service.CoursService;
import com.iit.training.service.FormateurService;
import com.iit.training.service.GroupeService;
import com.iit.training.service.SeanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/seances")
public class SeanceController {

    @Autowired
    private SeanceService seanceService;

    @Autowired
    private CoursService coursService;

    @Autowired
    private FormateurService formateurService;

    @Autowired
    private GroupeService groupeService;

    @GetMapping
    public String listeSeances(@RequestParam(value = "groupeId", required = false) Long groupeId,
                               Model model) {
        model.addAttribute("title", "Séances");
        model.addAttribute("activePage", "seances");

        if (groupeId != null) {
            model.addAttribute("seances", seanceService.getSeancesByGroupeDTO(groupeId));
        } else {
            model.addAttribute("seances", seanceService.getAllSeancesDTO());
        }

        model.addAttribute("selectedGroupeId", groupeId);
        model.addAttribute("coursList", coursService.getAllCours());
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("groupesList", groupeService.getAllGroupesDTO());
        model.addAttribute("seance", new SeanceDTO());

        return "admin/layout";
    }

    @PostMapping("/ajouter")
    public String ajouterSeance(@ModelAttribute SeanceDTO seanceDTO,
                                RedirectAttributes redirectAttributes) {
        try {
            seanceService.saveSeanceDTO(seanceDTO);
            redirectAttributes.addFlashAttribute("success", "Séance ajoutée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seances";
    }

    @GetMapping("/modifier/{id}")
    public String modifierSeanceForm(@PathVariable Long id, Model model) {
        model.addAttribute("title", "Modifier Séance");
        model.addAttribute("activePage", "update-seance");

        SeanceDTO seanceDTO = seanceService.getSeanceDTOById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée avec l'id: " + id));

        model.addAttribute("seance", seanceDTO);
        model.addAttribute("coursList", coursService.getAllCours());
        model.addAttribute("formateursList", formateurService.getAllFormateurs());
        model.addAttribute("groupesList", groupeService.getAllGroupesDTO());

        return "admin/layout";
    }

    @PostMapping("/modifier/{id}")
    public String modifierSeance(@PathVariable Long id,
                                 @ModelAttribute SeanceDTO seanceDTO,
                                 RedirectAttributes redirectAttributes) {
        try {
            seanceDTO.setId(id);
            seanceService.updateSeanceDTO(id, seanceDTO);
            redirectAttributes.addFlashAttribute("success", "Séance modifiée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seances";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimerSeance(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            seanceService.deleteSeance(id);
            redirectAttributes.addFlashAttribute("success", "Séance supprimée avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/seances";
    }
}