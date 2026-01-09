package com.iit.training.controller.web;

import com.iit.training.entity.Role;
import com.iit.training.entity.Utilisateur;
import com.iit.training.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

	@Autowired
	private UtilisateurService utilisateurService;

	// Page principale de gestion des utilisateurs
	@GetMapping
	public String listUtilisateurs(Model model) {
		List<Utilisateur> utilisateurs = utilisateurService.getAllUsers();
		model.addAttribute("utilisateurs", utilisateurs);
		model.addAttribute("pageTitle", "Gestion des Utilisateurs");
		return "admin/utilisateurs/list";
	}

	// Formulaire d'ajout d'utilisateur
	@GetMapping("/nouveau")
	public String showAddForm(Model model) {
		model.addAttribute("utilisateur", new Utilisateur());
		model.addAttribute("roles", Role.values());
		model.addAttribute("pageTitle", "Ajouter un Utilisateur");
		return "admin/utilisateurs/form";
	}

	// Traitement de l'ajout
	@PostMapping("/enregistrer")
	public String saveUtilisateur(@ModelAttribute Utilisateur utilisateur, RedirectAttributes redirectAttributes) {
		try {
			utilisateurService.createUser(utilisateur);
			redirectAttributes.addFlashAttribute("success", "Utilisateur créé avec succès!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
		}
		return "redirect:/admin/utilisateurs";
	}

	// Formulaire de modification
	@GetMapping("/modifier/{id}")
	public String showEditForm(@PathVariable Long id, Model model) {
		utilisateurService.getUserById(id).ifPresent(utilisateur -> {
			model.addAttribute("utilisateur", utilisateur);
			model.addAttribute("roles", Role.values());
			model.addAttribute("pageTitle", "Modifier l'Utilisateur");
		});
		return "admin/utilisateurs/form";
	}

	// Traitement de la modification
	@PostMapping("/modifier/{id}")
	public String updateUtilisateur(@PathVariable Long id, @ModelAttribute Utilisateur utilisateur,
			RedirectAttributes redirectAttributes) {
		try {
			utilisateurService.updateUser(id, utilisateur);
			redirectAttributes.addFlashAttribute("success", "Utilisateur modifié avec succès!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
		}
		return "redirect:/admin/utilisateurs";
	}

	// Changer le statut (activer/désactiver)
	@GetMapping("/toggle-status/{id}")
	public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			utilisateurService.getUserById(id).ifPresent(utilisateur -> {
				boolean newStatus = !utilisateur.isEnabled();
				utilisateurService.toggleUserStatus(id, newStatus);
				String message = newStatus ? "activé" : "désactivé";
				redirectAttributes.addFlashAttribute("success", "Utilisateur " + message + " avec succès!");
			});
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
		}
		return "redirect:/admin/utilisateurs";
	}

	// Supprimer un utilisateur
	@GetMapping("/supprimer/{id}")
	public String deleteUtilisateur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			utilisateurService.deleteUser(id);
			redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
		}
		return "redirect:/admin/utilisateurs";
	}

	// Page de changement de mot de passe
	@GetMapping("/changer-mot-de-passe/{id}")
	public String showChangePasswordForm(@PathVariable Long id, Model model) {
		utilisateurService.getUserById(id).ifPresent(utilisateur -> {
			model.addAttribute("utilisateur", utilisateur);
			model.addAttribute("pageTitle", "Changer le mot de passe");
		});
		return "admin/utilisateurs/change-password";
	}

	// Traitement du changement de mot de passe
	@PostMapping("/changer-mot-de-passe/{id}")
	public String changePassword(@PathVariable Long id, @RequestParam String newPassword,
			@RequestParam String confirmPassword, RedirectAttributes redirectAttributes) {
		try {
			if (!newPassword.equals(confirmPassword)) {
				redirectAttributes.addFlashAttribute("error", "Les mots de passe ne correspondent pas!");
				return "redirect:/admin/utilisateurs/changer-mot-de-passe/" + id;
			}

			utilisateurService.changePassword(id, newPassword);
			redirectAttributes.addFlashAttribute("success", "Mot de passe changé avec succès!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
		}
		return "redirect:/admin/utilisateurs";
	}
}