package com.iit.training.controller.web;

import com.iit.training.dto.EtudiantDTO;
import com.iit.training.entity.Groupe;
import com.iit.training.service.EtudiantService;
import com.iit.training.service.GroupeService;
import com.iit.training.service.NoteService;
import com.iit.training.service.PDFBulletinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/etudiants")
public class EtudiantController {
    
    @Autowired
    private EtudiantService etudiantService;
    
    @Autowired
    private GroupeService groupeService;
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private PDFBulletinService pdfBulletinService;
    
    @GetMapping
    public String listeEtudiants(Model model) {
        List<Groupe> groupes = groupeService.getAllGroupes();
        model.addAttribute("title", "Étudiants");
        model.addAttribute("activePage", "etudiants");
        model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        model.addAttribute("etudiant", new EtudiantDTO());
        model.addAttribute("groupes", groupes);
        return "admin/layout";
    }
    
    @PostMapping("/ajouter")
    public String ajouterEtudiant(@ModelAttribute EtudiantDTO etudiantDTO) {
        try {
            etudiantService.saveEtudiantDTO(etudiantDTO);
            return "redirect:/admin/etudiants?success=ajout";
        } catch (RuntimeException e) {
            return "redirect:/admin/etudiants?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/modifier/{id}")
    public String modifierEtudiantForm(@PathVariable Long id, Model model) {
        List<Groupe> groupes = groupeService.getAllGroupes();
        model.addAttribute("title", "Modifier l'Étudiant");
        model.addAttribute("activePage", "modifier-etudiant");
        model.addAttribute("etudiant", etudiantService.getEtudiantDTOById(id)
                .orElse(new EtudiantDTO()));
        model.addAttribute("groupes", groupes);
        return "admin/modifier-etudiant";
    }
    
    @PostMapping("/modifier/{id}")
    public String modifierEtudiant(@PathVariable Long id, @ModelAttribute EtudiantDTO etudiantDTO) {
        try {
            etudiantService.updateEtudiantDTO(id, etudiantDTO);
            return "redirect:/admin/etudiants?success=modification";
        } catch (RuntimeException e) {
            return "redirect:/admin/etudiants?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/supprimer/{id}")
    public String supprimerEtudiant(@PathVariable Long id) {
        try {
            etudiantService.deleteEtudiant(id);
            return "redirect:/admin/etudiants?success=suppression";
        } catch (RuntimeException e) {
            return "redirect:/admin/etudiants?error=" + e.getMessage();
        }
    }
    
    @GetMapping("/rechercher")
    public String rechercherEtudiants(@RequestParam String nom, Model model) {
        model.addAttribute("title", "Recherche d'Étudiants");
        model.addAttribute("activePage", "etudiants");
        model.addAttribute("recherche", nom);
        model.addAttribute("etudiants", etudiantService.searchEtudiantsByNom(nom));
        model.addAttribute("etudiant", new EtudiantDTO());
        return "admin/layout";
    }
    
    @GetMapping("/{id}/moyenne")
    @ResponseBody
    public Double getMoyenneEtudiant(@PathVariable Long id) {
        return noteService.calculerMoyenneGeneraleEtudiant(id);
    }
    
    @GetMapping("/{id}/bulletin")
    public ResponseEntity<byte[]> generateBulletinPDF(@PathVariable Long id) throws IOException {
        byte[] pdfContent = pdfBulletinService.generateBulletinPDF(id);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "bulletin_" + id + ".pdf");
        headers.setContentLength(pdfContent.length);
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfContent);
    }
    
    @GetMapping("/bulletin")
    public String bulletinForm(Model model) {
        model.addAttribute("title", "Générer Bulletin de Notes");
        model.addAttribute("activePage", "bulletin");
        model.addAttribute("etudiants", etudiantService.getAllEtudiants());
        return "admin/bulletin-form";
    }
    
    @PostMapping("/bulletin")
    public ResponseEntity<byte[]> generateBulletinForEtudiant(@RequestParam Long etudiantId) throws IOException {
        return generateBulletinPDF(etudiantId);
    }
}