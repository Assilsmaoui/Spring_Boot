package com.iit.training.service;

import com.iit.training.entity.Groupe;
import com.iit.training.entity.Cours;
import com.iit.training.entity.Etudiant;
import com.iit.training.dto.GroupeDTO;
import com.iit.training.repository.GroupeRepository;
import com.iit.training.repository.CoursRepository;
import com.iit.training.repository.EtudiantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class GroupeService {
    
    @Autowired
    private GroupeRepository groupeRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    // === MÉTHODES AVEC ENTITÉ ===
    
    public Groupe saveGroupe(Groupe groupe) {
        if (groupeRepository.findByNom(groupe.getNom()).isPresent()) {
            throw new RuntimeException("Un groupe avec ce nom existe déjà");
        }
        return groupeRepository.save(groupe);
    }
    
    @Transactional(readOnly = true)
    public List<Groupe> getAllGroupes() {
        return groupeRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Groupe> getGroupeById(Long id) {
        return groupeRepository.findById(id);
    }
    
    public Groupe updateGroupe(Long id, Groupe groupeDetails) {
        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + id));
        
        // Vérifier si le nom change et s'il est déjà utilisé
        if (!groupe.getNom().equals(groupeDetails.getNom()) && 
            groupeRepository.findByNom(groupeDetails.getNom()).isPresent()) {
            throw new RuntimeException("Ce nom de groupe est déjà utilisé");
        }
        
        groupe.setNom(groupeDetails.getNom());
        groupe.setDescription(groupeDetails.getDescription());
        return groupeRepository.save(groupe);
    }
    
    public void deleteGroupe(Long id) {
        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + id));
        groupeRepository.delete(groupe);
    }
    
    @Transactional(readOnly = true)
    public Optional<Groupe> getGroupeByNom(String nom) {
        return groupeRepository.findByNom(nom);
    }
    
    @Transactional(readOnly = true)
    public List<Groupe> getGroupesByCours(String coursCode) {
        return groupeRepository.findByCoursCode(coursCode);
    }
    
    public Groupe addCoursToGroupe(Long groupeId, String coursCode) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + groupeId));
        Cours cours = coursRepository.findById(coursCode)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + coursCode));
        
        if (!groupe.getCours().contains(cours)) {
            groupe.addCours(cours);
            return groupeRepository.save(groupe);
        } else {
            throw new RuntimeException("Le cours est déjà associé à ce groupe");
        }
    }
    
    public Groupe removeCoursFromGroupe(Long groupeId, String coursCode) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + groupeId));
        Cours cours = coursRepository.findById(coursCode)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + coursCode));
        
        if (groupe.getCours().contains(cours)) {
            groupe.removeCours(cours);
            return groupeRepository.save(groupe);
        } else {
            throw new RuntimeException("Le cours n'est pas associé à ce groupe");
        }
    }
    
    @Transactional(readOnly = true)
    public List<Cours> getCoursByGroupe(Long groupeId) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + groupeId));
        return groupe.getCours();
    }
    
    // === MÉTHODES AVEC DTO ===
    
    @Transactional(readOnly = true)
    public GroupeDTO convertToDTO(Groupe groupe) {
        GroupeDTO dto = new GroupeDTO();
        dto.setId(groupe.getId());
        dto.setNom(groupe.getNom());
        dto.setDescription(groupe.getDescription());
        
        // Ajouter les IDs des étudiants
        if (groupe.getEtudiants() != null) {
            dto.setEtudiantsIds(groupe.getEtudiants().stream()
                    .map(Etudiant::getId)
                    .collect(Collectors.toList()));
        }
        
        // Ajouter les codes des cours
        if (groupe.getCours() != null) {
            dto.setCoursCodes(groupe.getCours().stream()
                    .map(Cours::getCode)
                    .collect(Collectors.toList()));
        }
        
        return dto;
    }
    
    public Groupe convertToEntity(GroupeDTO groupeDTO) {
        Groupe groupe = new Groupe();
        groupe.setId(groupeDTO.getId());
        groupe.setNom(groupeDTO.getNom());
        groupe.setDescription(groupeDTO.getDescription());
        
        // Note: Pour les étudiants et cours, vous aurez besoin de méthodes séparées
        // pour les assigner, car cela nécessite de charger les entités depuis la base
        
        return groupe;
    }
    
    @Transactional(readOnly = true)
    public List<GroupeDTO> getAllGroupesDTO() {
        return groupeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Optional<GroupeDTO> getGroupeDTOById(Long id) {
        return groupeRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public GroupeDTO saveGroupeDTO(GroupeDTO groupeDTO) {
        if (groupeRepository.findByNom(groupeDTO.getNom()).isPresent()) {
            throw new RuntimeException("Un groupe avec ce nom existe déjà");
        }
        
        Groupe groupe = convertToEntity(groupeDTO);
        if (groupeDTO.getCoursCodes() != null && !groupeDTO.getCoursCodes().isEmpty()) {
            for (String code : groupeDTO.getCoursCodes()) {
                Cours cours = coursRepository.findById(code)
                        .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
                groupe.addCours(cours);
            }
        }
        Groupe savedGroupe = groupeRepository.save(groupe);
        return convertToDTO(savedGroupe);
    }
    
    public GroupeDTO updateGroupeDTO(Long id, GroupeDTO groupeDTO) {
        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + id));
        
        if (!groupe.getNom().equals(groupeDTO.getNom()) && 
            groupeRepository.findByNom(groupeDTO.getNom()).isPresent()) {
            throw new RuntimeException("Ce nom de groupe est déjà utilisé");
        }
        
        groupe.setNom(groupeDTO.getNom());
        groupe.setDescription(groupeDTO.getDescription());

        // Mise à jour des cours affectés
        if (groupe.getCours() != null) {
            groupe.getCours().forEach(c -> c.getGroupes().remove(groupe));
            groupe.getCours().clear();
        }
        if (groupeDTO.getCoursCodes() != null && !groupeDTO.getCoursCodes().isEmpty()) {
            for (String code : groupeDTO.getCoursCodes()) {
                Cours cours = coursRepository.findById(code)
                        .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
                groupe.addCours(cours);
            }
        }
        Groupe updatedGroupe = groupeRepository.save(groupe);
        return convertToDTO(updatedGroupe);
    }
    
    // === MÉTHODES UTILITAIRES ===
    
    @Transactional(readOnly = true)
    public boolean existsByNom(String nom) {
        return groupeRepository.existsByNom(nom);
    }
    
    @Transactional(readOnly = true)
    public List<Groupe> searchByNom(String nom) {
        return groupeRepository.findByNomContainingIgnoreCase(nom);
    }
    
    @Transactional(readOnly = true)
    public List<GroupeDTO> searchByNomDTO(String nom) {
        return groupeRepository.findByNomContainingIgnoreCase(nom)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public void assignEtudiantsToGroupe(Long groupeId, List<Long> etudiantsIds) {
        Groupe groupe = groupeRepository.findById(groupeId)
                .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + groupeId));
        
        // Retirer tous les étudiants actuels
        groupe.getEtudiants().forEach(etudiant -> etudiant.setGroupe(null));
        groupe.getEtudiants().clear();
        
        // Ajouter les nouveaux étudiants
        for (Long etudiantId : etudiantsIds) {
            Etudiant etudiant = etudiantRepository.findById(etudiantId)
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + etudiantId));
            groupe.addEtudiant(etudiant);
        }
        
        groupeRepository.save(groupe);
    }
}