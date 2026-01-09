package com.iit.training.service;

import com.iit.training.dto.FormateurDTO;
import com.iit.training.entity.Formateur;
import com.iit.training.repository.FormateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FormateurService {
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Autowired
    private UtilisateurService utilisateurService;
    
    public FormateurDTO saveFormateur(FormateurDTO formateurDTO) {
        Formateur formateur = convertToEntity(formateurDTO);
        Formateur saved = formateurRepository.save(formateur);
        return convertToDTO(saved);
    }
    
    public List<FormateurDTO> getAllFormateurs() {
        // CORRECTION : Retourner toujours une liste (même vide)
        return formateurRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<FormateurDTO> getFormateurById(Long id) {
        return formateurRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public FormateurDTO updateFormateur(Long id, FormateurDTO formateurDTO) {
        Formateur formateur = formateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'ID: " + id));
        
        formateur.setNom(formateurDTO.getNom());
        formateur.setSpecialite(formateurDTO.getSpecialite());
        formateur.setEmail(formateurDTO.getEmail());
        
        Formateur updated = formateurRepository.save(formateur);
        return convertToDTO(updated);
    }
    
    public void deleteFormateur(Long id) {
        if (!formateurRepository.existsById(id)) {
            throw new RuntimeException("Formateur non trouvé avec l'ID: " + id);
        }
        formateurRepository.deleteById(id);
    }
    
    // Résoudre formateur par utilisateur connecté
    public Optional<Formateur> getFormateurByUsername(String username) {
        return formateurRepository.findByUtilisateurUsername(username);
    }
    
    public Optional<Formateur> getFormateurByUtilisateurId(Long utilisateurId) {
        return formateurRepository.findByUtilisateurId(utilisateurId);
    }
    
    private FormateurDTO convertToDTO(Formateur formateur) {
        FormateurDTO dto = new FormateurDTO();
        dto.setId(formateur.getId());
        dto.setNom(formateur.getNom());
        dto.setSpecialite(formateur.getSpecialite());
        dto.setEmail(formateur.getEmail());
        dto.setDateCreation(formateur.getDateCreation());
        return dto;
    }
    
    private Formateur convertToEntity(FormateurDTO dto) {
        Formateur formateur = new Formateur();
        formateur.setId(dto.getId());
        formateur.setNom(dto.getNom());
        formateur.setSpecialite(dto.getSpecialite());
        formateur.setEmail(dto.getEmail());
        return formateur;
    }

    public List<FormateurDTO> getFormateursBySpecialiteDTO(String specialite) {
        return formateurRepository.findBySpecialiteContainingIgnoreCase(specialite)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FormateurDTO> searchFormateursByNomDTO(String nom) {
        return formateurRepository.findByNomContainingIgnoreCase(nom)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}