package com.iit.training.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.iit.training.dto.EtudiantDTO;
import com.iit.training.entity.Etudiant;
import com.iit.training.entity.Groupe;
import com.iit.training.repository.EtudiantRepository;

@Service
public class EtudiantService {
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private GroupeService groupeService;
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    // === MÉTHODES AVEC ENTITÉ (pour Thymeleaf) ===
    
    public Etudiant saveEtudiant(Etudiant etudiant) {
        // Vérifier si le matricule existe déjà
        if (etudiantRepository.findByMatricule(etudiant.getMatricule()).isPresent()) {
            throw new RuntimeException("Un étudiant avec ce matricule existe déjà");
        }
        // Vérifier si l'email existe déjà
        if (etudiantRepository.findByEmail(etudiant.getEmail()).isPresent()) {
            throw new RuntimeException("Un étudiant avec cet email existe déjà");
        }
        return etudiantRepository.save(etudiant);
    }
    
    public List<Etudiant> getAllEtudiants() {
        return etudiantRepository.findAll();
    }
    
    public Optional<Etudiant> getEtudiantById(Long id) {
        return etudiantRepository.findById(id);
    }
    
    public Optional<Etudiant> getEtudiantByMatricule(String matricule) {
        return etudiantRepository.findByMatricule(matricule);
    }
    
    public Etudiant updateEtudiant(Long id, Etudiant etudiantDetails) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + id));
        
        // Vérifier si le nouveau matricule n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getMatricule().equals(etudiantDetails.getMatricule()) && 
            etudiantRepository.findByMatricule(etudiantDetails.getMatricule()).isPresent()) {
            throw new RuntimeException("Ce matricule est déjà utilisé par un autre étudiant");
        }
        
        // Vérifier si le nouvel email n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getEmail().equals(etudiantDetails.getEmail()) && 
            etudiantRepository.findByEmail(etudiantDetails.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé par un autre étudiant");
        }
        
        etudiant.setMatricule(etudiantDetails.getMatricule());
        etudiant.setNom(etudiantDetails.getNom());
        etudiant.setPrenom(etudiantDetails.getPrenom());
        etudiant.setEmail(etudiantDetails.getEmail());
        
        return etudiantRepository.save(etudiant);
    }
    
    public void deleteEtudiant(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + id));
        etudiantRepository.delete(etudiant);
    }
    
    public List<Etudiant> searchEtudiantsByNom(String nom) {
        return etudiantRepository.findByNomContainingIgnoreCase(nom);
    }
    
    public List<Etudiant> searchEtudiantsByPrenom(String prenom) {
        return etudiantRepository.findByPrenomContainingIgnoreCase(prenom);
    }
    
    // Résoudre étudiant par utilisateur connecté
    public Optional<Etudiant> getEtudiantByUsername(String username) {
        return etudiantRepository.findByUtilisateurUsername(username);
    }
    
    public Optional<Etudiant> getEtudiantByUtilisateurId(Long utilisateurId) {
        return etudiantRepository.findByUtilisateurId(utilisateurId);
    }
    
    // === MÉTHODES AVEC DTO (pour API REST) ===
    
    // Convertir Entity vers DTO
    public EtudiantDTO convertToDTO(Etudiant etudiant) {
        EtudiantDTO dto = new EtudiantDTO(
            etudiant.getId(),
            etudiant.getMatricule(),
            etudiant.getNom(),
            etudiant.getPrenom(),
            etudiant.getEmail(),
            etudiant.getDateInscription()
        );
        if (etudiant.getGroupe() != null) {
            dto.setGroupeId(etudiant.getGroupe().getId());
        }
        return dto;
    }
    
    // Convertir DTO vers Entity
    public Etudiant convertToEntity(EtudiantDTO etudiantDTO) {
        Etudiant etudiant = new Etudiant();
        etudiant.setId(etudiantDTO.getId());
        etudiant.setMatricule(etudiantDTO.getMatricule());
        etudiant.setNom(etudiantDTO.getNom());
        etudiant.setPrenom(etudiantDTO.getPrenom());
        etudiant.setEmail(etudiantDTO.getEmail());
        
        // Gérer l'affectation du groupe si un ID est fourni
        if (etudiantDTO.getGroupeId() != null) {
            Groupe groupe = groupeService.getGroupeById(etudiantDTO.getGroupeId())
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + etudiantDTO.getGroupeId()));
            etudiant.setGroupe(groupe);
        }
        
        return etudiant;
    }
    
    // GET all étudiants as DTO
    public List<EtudiantDTO> getAllEtudiantsDTO() {
        return etudiantRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // GET étudiant by ID as DTO
    public Optional<EtudiantDTO> getEtudiantDTOById(Long id) {
        return etudiantRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    // CREATE étudiant from DTO
    public EtudiantDTO saveEtudiantDTO(EtudiantDTO etudiantDTO) {
        // Vérifier si le matricule existe déjà
        if (etudiantRepository.findByMatricule(etudiantDTO.getMatricule()).isPresent()) {
            throw new RuntimeException("Un étudiant avec ce matricule existe déjà");
        }
        // Vérifier si l'email existe déjà
        if (etudiantRepository.findByEmail(etudiantDTO.getEmail()).isPresent()) {
            throw new RuntimeException("Un étudiant avec cet email existe déjà");
        }
        
        Etudiant etudiant = convertToEntity(etudiantDTO);
        Etudiant savedEtudiant = etudiantRepository.save(etudiant);
        return convertToDTO(savedEtudiant);
    }
    
    // UPDATE étudiant from DTO
    public EtudiantDTO updateEtudiantDTO(Long id, EtudiantDTO etudiantDTO) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + id));
        
        // Vérifier si le nouveau matricule n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getMatricule().equals(etudiantDTO.getMatricule()) && 
            etudiantRepository.findByMatricule(etudiantDTO.getMatricule()).isPresent()) {
            throw new RuntimeException("Ce matricule est déjà utilisé par un autre étudiant");
        }
        
        // Vérifier si le nouvel email n'est pas déjà utilisé par un autre étudiant
        if (!etudiant.getEmail().equals(etudiantDTO.getEmail()) && 
            etudiantRepository.findByEmail(etudiantDTO.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé par un autre étudiant");
        }
        
        // Mettre à jour les champs de base
        etudiant.setMatricule(etudiantDTO.getMatricule());
        etudiant.setNom(etudiantDTO.getNom());
        etudiant.setPrenom(etudiantDTO.getPrenom());
        etudiant.setEmail(etudiantDTO.getEmail());
        
        // Mettre à jour le groupe si nécessaire
        if (etudiantDTO.getGroupeId() != null) {
            Groupe groupe = groupeService.getGroupeById(etudiantDTO.getGroupeId())
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + etudiantDTO.getGroupeId()));
            etudiant.setGroupe(groupe);
        } else {
            etudiant.setGroupe(null); // Si aucun groupe n'est sélectionné
        }
        
        Etudiant updatedEtudiant = etudiantRepository.save(etudiant);
        return convertToDTO(updatedEtudiant);
    }
    
    // Recherche par nom avec DTO
    public List<EtudiantDTO> searchEtudiantsByNomDTO(String nom) {
        return etudiantRepository.findByNomContainingIgnoreCase(nom)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}