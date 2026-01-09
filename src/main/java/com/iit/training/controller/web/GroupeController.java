package com.iit.training.controller.web;

import com.iit.training.dto.GroupeDTO;
import com.iit.training.service.CoursService;
import com.iit.training.service.GroupeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/groupes")
public class GroupeController {

    @Autowired
    private GroupeService groupeService;

    @Autowired
    private CoursService coursService;

    @GetMapping
    public String listeGroupes(Model model) {
        model.addAttribute("title", "Groupes");
        model.addAttribute("activePage", "groupes");
        model.addAttribute("groupesList", groupeService.getAllGroupesDTO());
        model.addAttribute("groupe", new GroupeDTO());
        model.addAttribute("coursList", coursService.getAllCoursDTO());
        return "admin/groupes";
    }

    @PostMapping("/ajouter")
    public String ajouterGroupe(@ModelAttribute GroupeDTO groupeDTO,
                                RedirectAttributes redirectAttributes) {
        try {
            groupeService.saveGroupeDTO(groupeDTO);
            redirectAttributes.addFlashAttribute("success", "Groupe ajouté avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/groupes";
    }

    @GetMapping("/modifier/{id}")
    public String modifierGroupeForm(@PathVariable Long id, Model model) {
        model.addAttribute("title", "Modifier Groupe");
        model.addAttribute("activePage", "groupes");

        GroupeDTO groupeDTO = groupeService.getGroupeDTOById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé"));

        model.addAttribute("groupe", groupeDTO);
        model.addAttribute("groupesList", groupeService.getAllGroupesDTO());
        model.addAttribute("coursList", coursService.getAllCoursDTO());

        return "admin/groupes";
    }

    @PostMapping("/modifier/{id}")
    public String modifierGroupe(@PathVariable Long id,
                                 @ModelAttribute GroupeDTO groupeDTO,
                                 RedirectAttributes redirectAttributes) {
        try {
            groupeDTO.setId(id);
            groupeService.updateGroupeDTO(id, groupeDTO);
            redirectAttributes.addFlashAttribute("success", "Groupe modifié avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/groupes";
    }

    @GetMapping("/supprimer/{id}")
    public String supprimerGroupe(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            groupeService.deleteGroupe(id);
            redirectAttributes.addFlashAttribute("success", "Groupe supprimé avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/groupes";
    }

    @GetMapping("/rechercher")
    public String rechercherGroupes(@RequestParam String nom, Model model) {
        model.addAttribute("title", "Recherche de Groupes");
        model.addAttribute("activePage", "groupes");
        model.addAttribute("recherche", nom);
        model.addAttribute("groupesList", groupeService.searchByNomDTO(nom));
        model.addAttribute("groupe", new GroupeDTO());
        model.addAttribute("coursList", coursService.getAllCoursDTO());
        return "admin/groupes";
    }
}