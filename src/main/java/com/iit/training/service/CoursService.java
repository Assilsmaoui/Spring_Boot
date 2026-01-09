package com.iit.training.service;

import com.iit.training.dto.CoursDTO;
import com.iit.training.entity.Cours;
import com.iit.training.entity.Formateur;
import com.iit.training.entity.Inscription;
import com.iit.training.entity.Specialite;
import com.iit.training.repository.CoursRepository;
import com.iit.training.repository.FormateurRepository;
import com.iit.training.repository.SpecialiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CoursService {
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private FormateurRepository formateurRepository;
    
    @Autowired
    private SpecialiteRepository specialiteRepository;
    
    // === MÉTHODES AVEC ENTITÉ ===
    
    public Cours saveCours(Cours cours) {
        // Vérifier si le code existe déjà
        if (coursRepository.findById(cours.getCode()).isPresent()) {
            throw new RuntimeException("Un cours avec ce code existe déjà");
        }
        return coursRepository.save(cours);
    }
    
    public List<Cours> getAllCours() {
        return coursRepository.findAll();
    }
    
    public Optional<Cours> getCoursByCode(String code) {
        return coursRepository.findById(code);
    }
    
    public Cours updateCours(String code, Cours coursDetails) {
        Cours cours = coursRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
        
        cours.setTitre(coursDetails.getTitre());
        cours.setDescription(coursDetails.getDescription());
        
        return coursRepository.save(cours);
    }
    
    public void deleteCours(String code) {
        Cours cours = coursRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
        coursRepository.delete(cours);
    }
    
    public List<Cours> searchCoursByTitre(String titre) {
        return coursRepository.findByTitreContainingIgnoreCase(titre);
    }
    
    public List<Cours> getCoursByFormateur(Long formateurId) {
        return coursRepository.findByFormateurId(formateurId);
    }
    
    public List<Cours> getCoursBySpecialite(Long specialiteId) {
        return coursRepository.findBySpecialiteId(specialiteId);
    }
    
    public Cours assignerFormateur(String code, Long formateurId) {
        Cours cours = coursRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
        Formateur formateur = formateurRepository.findById(formateurId)
                .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'id: " + formateurId));
        
        cours.setFormateur(formateur);
        return coursRepository.save(cours);
    }
    
    public Cours assignerSpecialite(String code, Long specialiteId) {
        Cours cours = coursRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
        Specialite specialite = specialiteRepository.findById(specialiteId)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée avec l'id: " + specialiteId));
        
        cours.setSpecialite(specialite);
        return coursRepository.save(cours);
    }
    
    // === MÉTHODES AVEC DTO ===
    
    public CoursDTO convertToDTO(Cours cours) {
        if (cours == null) {
            return null;
        }
        CoursDTO dto = new CoursDTO();
        dto.setCode(cours.getCode());
        dto.setTitre(cours.getTitre());
        dto.setDescription(cours.getDescription());
        dto.setCoefficient(cours.getCoefficient());
        dto.setSemestre(cours.getSemestre());
        if (cours.getFormateur() != null) {
            dto.setFormateurId(cours.getFormateur().getId());
            dto.setFormateurNom(cours.getFormateur().getNom() + (cours.getFormateur().getSpecialite() != null ? " (" + cours.getFormateur().getSpecialite() + ")" : ""));
        }
        if (cours.getSpecialite() != null) {
            dto.setSpecialiteId(cours.getSpecialite().getId());
            dto.setSpecialiteNom(cours.getSpecialite().getNom());
        }
        return dto;
    }
    
    public Cours convertToEntity(CoursDTO coursDTO) {
        if (coursDTO == null) {
            return null;
        }
        Cours cours = new Cours();
        cours.setCode(coursDTO.getCode());
        cours.setTitre(coursDTO.getTitre());
        cours.setDescription(coursDTO.getDescription());
        cours.setCoefficient(coursDTO.getCoefficient());
        cours.setSemestre(coursDTO.getSemestre());
        
        // Charger les entités associées
        if (coursDTO.getFormateurId() != null) {
            Formateur formateur = formateurRepository.findById(coursDTO.getFormateurId())
                    .orElse(null);
            cours.setFormateur(formateur);
        }
        
        if (coursDTO.getSpecialiteId() != null) {
            Specialite specialite = specialiteRepository.findById(coursDTO.getSpecialiteId())
                    .orElse(null);
            cours.setSpecialite(specialite);
        }
        
        return cours;
    }
    
    public List<CoursDTO> getAllCoursDTO() {
        return coursRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<CoursDTO> getCoursDTOByCode(String code) {
        return coursRepository.findById(code)
                .map(this::convertToDTO);
    }
    
    public CoursDTO saveCoursDTO(CoursDTO coursDTO) {
        // Vérifier si le code existe déjà
        if (coursRepository.findById(coursDTO.getCode()).isPresent()) {
            throw new RuntimeException("Un cours avec ce code existe déjà");
        }
        
        Cours cours = convertToEntity(coursDTO);
        Cours savedCours = coursRepository.save(cours);
        return convertToDTO(savedCours);
    }
    
    public CoursDTO updateCoursDTO(String code, CoursDTO coursDTO) {
        Cours cours = coursRepository.findById(code)
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + code));
        
        cours.setTitre(coursDTO.getTitre());
        cours.setDescription(coursDTO.getDescription());
        cours.setCoefficient(coursDTO.getCoefficient());
        cours.setSemestre(coursDTO.getSemestre());
        
        // Formateur
        if (coursDTO.getFormateurId() != null) {
            Formateur formateur = formateurRepository.findById(coursDTO.getFormateurId())
                    .orElseThrow(() -> new RuntimeException("Formateur non trouvé"));
            cours.setFormateur(formateur);
        } else {
            cours.setFormateur(null);
        }
        // Spécialité
        if (coursDTO.getSpecialiteId() != null) {
            Specialite specialite = specialiteRepository.findById(coursDTO.getSpecialiteId())
                    .orElseThrow(() -> new RuntimeException("Spécialité non trouvée"));
            cours.setSpecialite(specialite);
        } else {
            cours.setSpecialite(null);
        }
        
        Cours updatedCours = coursRepository.save(cours);
        return convertToDTO(updatedCours);
    }
    
    public List<CoursDTO> searchCoursByTitreDTO(String titre) {
        return coursRepository.findByTitreContainingIgnoreCase(titre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CoursDTO> getCoursByFormateurDTO(Long formateurId) {
        return coursRepository.findByFormateurId(formateurId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<CoursDTO> getCoursBySpecialiteDTO(Long specialiteId) {
        return coursRepository.findBySpecialiteId(specialiteId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
 

    public int getNombreInscriptionsByCours(String codeCours) {
        Optional<Cours> cours = coursRepository.findById(codeCours);
        return cours.map(c -> c.getInscriptions().size()).orElse(0);
    }

    public int getNombreEtudiantsByCours(String codeCours) {
        Optional<Cours> cours = coursRepository.findById(codeCours);
        if (cours.isPresent()) {
            return cours.get().getInscriptions().stream()
                .map(Inscription::getEtudiant)
                .collect(Collectors.toSet())
                .size();
        }
        return 0;
    }

    public String getStatutCours(String codeCours) {
        Optional<Cours> cours = coursRepository.findById(codeCours);
        if (cours.isPresent()) {
            // Logique pour déterminer le statut
            // Ex: si le cours a un formateur assigné et au moins 5 étudiants
            if (cours.get().getFormateur() != null && 
                getNombreEtudiantsByCours(codeCours) >= 5) {
                return "Actif";
            } else if (cours.get().getFormateur() == null) {
                return "En attente";
            } else {
                return "Inactif";
            }
        }
        return "Inconnu";
    }
}