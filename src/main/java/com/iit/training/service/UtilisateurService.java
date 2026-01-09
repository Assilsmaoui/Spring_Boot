// com.ilt.training.service.UtilisateurService.java
package com.iit.training.service;

import com.iit.training.entity.Role;
import com.iit.training.entity.Utilisateur;
import com.iit.training.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UtilisateurService {

	@Autowired
	private UtilisateurRepository utilisateurRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	// Créer un nouvel utilisateur
	public Utilisateur createUser(Utilisateur utilisateur) {
		// Encoder le mot de passe
		utilisateur.setPassword(passwordEncoder.encode(utilisateur.getPassword()));
		utilisateur.setCreatedAt(LocalDateTime.now());
		return utilisateurRepository.save(utilisateur);
	}

	// Mettre à jour un utilisateur
	public Utilisateur updateUser(Long id, Utilisateur userDetails) {
		Utilisateur utilisateur = utilisateurRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

		if (userDetails.getUsername() != null) {
			utilisateur.setUsername(userDetails.getUsername());
		}
		if (userDetails.getEmail() != null) {
			utilisateur.setEmail(userDetails.getEmail());
		}
		if (userDetails.getRole() != null) {
			utilisateur.setRole(userDetails.getRole());
		}

		return utilisateurRepository.save(utilisateur);
	}

	// Changer le mot de passe
	public void changePassword(Long userId, String newPassword) {
		utilisateurRepository.updatePassword(userId, passwordEncoder.encode(newPassword));
	}

	// Trouver un utilisateur par ID
	public Optional<Utilisateur> getUserById(Long id) {
		return utilisateurRepository.findById(id);
	}

	// Trouver un utilisateur par username
	public Optional<Utilisateur> getUserByUsername(String username) {
		return utilisateurRepository.findByUsername(username);
	}

	// Trouver tous les utilisateurs
	public List<Utilisateur> getAllUsers() {
		return utilisateurRepository.findAll();
	}

	// Trouver les utilisateurs par rôle
	public List<Utilisateur> getUsersByRole(Role role) {
		return utilisateurRepository.findByRole(role.name());
	}

	// Supprimer un utilisateur
	public void deleteUser(Long id) {
		utilisateurRepository.deleteById(id);
	}

	// Activer/désactiver un utilisateur
	public void toggleUserStatus(Long id, boolean enabled) {
		utilisateurRepository.updateUserStatus(id, enabled);
	}

	// Vérifier si un username existe déjà
	public boolean usernameExists(String username) {
		return utilisateurRepository.existsByUsername(username);
	}

	// Vérifier si un email existe déjà
	public boolean emailExists(String email) {
		return utilisateurRepository.existsByEmail(email);
	}

	// Rechercher des utilisateurs
	public List<Utilisateur> searchUsers(String searchTerm) {
		return utilisateurRepository.findByUsernameContainingIgnoreCase(searchTerm);
	}

	// Pagination des utilisateurs
	public Page<Utilisateur> getAllUsers(Pageable pageable) {
		return utilisateurRepository.findAll(pageable);
	}

	// Compter les utilisateurs par rôle
	public long countUsersByRole(Role role) {
		return utilisateurRepository.countByRole(role.name());
	}

	// Obtenir des statistiques
	public long getTotalUsers() {
		return utilisateurRepository.count();
	}

	public long getActiveUsersCount() {
		return utilisateurRepository.countByEnabled(true);
	}

	public long getInactiveUsersCount() {
		return utilisateurRepository.countByEnabled(false);
	}

	// Créer un utilisateur admin par défaut (pour l'initialisation)
	public void createDefaultAdmin() {
		if (!utilisateurRepository.existsByUsername("admin")) {
			Utilisateur admin = new Utilisateur();
			admin.setUsername("admin");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setEmail("admin@formation.com");
			admin.setRole(Role.ADMIN);
			admin.setEnabled(true);
			admin.setCreatedAt(LocalDateTime.now());

			utilisateurRepository.save(admin);
			System.out.println("Admin utilisateur créé avec succès");
		}
	}
	
	// Créer tous les utilisateurs de test pour l'API
	public void createDefaultUsers() {
		// Admin
		if (!utilisateurRepository.existsByUsername("admin")) {
			Utilisateur admin = new Utilisateur();
			admin.setUsername("admin");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setEmail("admin@formation.com");
			admin.setRole(Role.ADMIN);
			admin.setEnabled(true);
			admin.setCreatedAt(LocalDateTime.now());
			utilisateurRepository.save(admin);
			System.out.println("✓ Utilisateur ADMIN créé: admin/admin123");
		}
		
		// Formateur
		if (!utilisateurRepository.existsByUsername("formateur")) {
			Utilisateur formateur = new Utilisateur();
			formateur.setUsername("formateur");
			formateur.setPassword(passwordEncoder.encode("formateur123"));
			formateur.setEmail("formateur@formation.com");
			formateur.setRole(Role.FORMATEUR);
			formateur.setEnabled(true);
			formateur.setCreatedAt(LocalDateTime.now());
			utilisateurRepository.save(formateur);
			System.out.println("✓ Utilisateur FORMATEUR créé: formateur/formateur123");
		}
		
		// Étudiant
		if (!utilisateurRepository.existsByUsername("etudiant")) {
			Utilisateur etudiant = new Utilisateur();
			etudiant.setUsername("etudiant");
			etudiant.setPassword(passwordEncoder.encode("etudiant123"));
			etudiant.setEmail("etudiant@formation.com");
			etudiant.setRole(Role.ETUDIANT);
			etudiant.setEnabled(true);
			etudiant.setCreatedAt(LocalDateTime.now());
			utilisateurRepository.save(etudiant);
			System.out.println("✓ Utilisateur ETUDIANT créé: etudiant/etudiant123");
		}
	}
}