package com.iit.training.service;

import com.iit.training.entity.Seance;
import com.iit.training.entity.Cours;
import com.iit.training.entity.Formateur;
import com.iit.training.entity.Groupe;
import com.iit.training.dto.SeanceDTO;
import com.iit.training.repository.SeanceRepository;
import com.iit.training.repository.CoursRepository;
import com.iit.training.repository.FormateurRepository;
import com.iit.training.repository.GroupeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Service pour gérer les séances
 */
@Service
public class SeanceService {
    
    @Autowired
    private SeanceRepository seanceRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private FormateurRepository formateurRepository;

    @Autowired
    private GroupeRepository groupeRepository;

    // === MÉTHODES AVEC ENTITÉ ===

    public Seance saveSeance(Seance seance) {
        validateSeance(seance);
        validateConflits(seance, null);
        return seanceRepository.save(seance);
    }

    public List<Seance> getAllSeances() {
        return seanceRepository.findAll();
    }

    public Optional<Seance> getSeanceById(Long id) {
        return seanceRepository.findById(id);
    }

    public List<Seance> getSeancesByCours(String coursCode) {
        return seanceRepository.findByCoursCode(coursCode);
    }

    public List<Seance> getSeancesByFormateur(Long formateurId) {
        return seanceRepository.findByFormateurId(formateurId);
    }

    public Seance updateSeance(Long id, Seance seanceDetails) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée avec l'id: " + id));

        validateSeance(seanceDetails);
        validateConflits(seanceDetails, id);

        seance.setDateHeureDebut(seanceDetails.getDateHeureDebut());
        seance.setDateHeureFin(seanceDetails.getDateHeureFin());
        seance.setSalle(seanceDetails.getSalle());
        seance.setCours(seanceDetails.getCours());
        seance.setFormateur(seanceDetails.getFormateur());
        seance.setGroupe(seanceDetails.getGroupe());

        return seanceRepository.save(seance);
    }

    public void deleteSeance(Long id) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée avec l'id: " + id));
        seanceRepository.delete(seance);
    }

    private void validateSeance(Seance seance) {
        if (seance == null) {
            throw new RuntimeException("Séance invalide");
        }
        if (seance.getCours() == null) {
            throw new RuntimeException("Cours obligatoire");
        }
        if (seance.getFormateur() == null) {
            throw new RuntimeException("Formateur obligatoire");
        }
        if (seance.getSalle() == null || seance.getSalle().trim().isEmpty()) {
            throw new RuntimeException("Salle obligatoire");
        }
        if (seance.getDateHeureDebut() == null || seance.getDateHeureFin() == null) {
            throw new RuntimeException("Date/heure de début et fin obligatoires");
        }
        if (!seance.getDateHeureDebut().isBefore(seance.getDateHeureFin())) {
            throw new RuntimeException("L'heure de fin doit être après l'heure de début");
        }
    }

    private void validateConflits(Seance seance, Long excludeId) {
        LocalDateTime debut = seance.getDateHeureDebut();
        LocalDateTime fin = seance.getDateHeureFin();

        List<Seance> conflitsFormateur = seanceRepository.findConflitsFormateur(
                seance.getFormateur().getId(), debut, fin);
        List<Seance> conflitsSalle = seanceRepository.findConflitsSalle(
                seance.getSalle(), debut, fin);

        if (excludeId != null) {
            conflitsFormateur = conflitsFormateur.stream().filter(s -> !excludeId.equals(s.getId())).collect(Collectors.toList());
            conflitsSalle = conflitsSalle.stream().filter(s -> !excludeId.equals(s.getId())).collect(Collectors.toList());
        }

        if (!conflitsFormateur.isEmpty()) {
            throw new RuntimeException("Conflit d'horaires: le formateur est déjà occupé sur ce créneau");
        }
        if (!conflitsSalle.isEmpty()) {
            throw new RuntimeException("Conflit d'horaires: la salle est déjà occupée sur ce créneau");
        }

        List<Long> groupeIds = new ArrayList<>();
        if (seance.getCours() != null && seance.getCours().getCode() != null) {
            List<Groupe> groupes = groupeRepository.findByCoursCode(seance.getCours().getCode());
            if (groupes != null) {
                for (Groupe g : groupes) {
                    if (g != null && g.getId() != null) {
                        groupeIds.add(g.getId());
                    }
                }
            }
        }

        if (!groupeIds.isEmpty()) {
            List<Seance> conflitsGroupes = seanceRepository.findConflitsGroupes(groupeIds, debut, fin);
            if (excludeId != null) {
                conflitsGroupes = conflitsGroupes.stream().filter(s -> !excludeId.equals(s.getId())).collect(Collectors.toList());
            }
            if (!conflitsGroupes.isEmpty()) {
                throw new RuntimeException("Conflit d'horaires: un ou plusieurs étudiants ont déjà une séance sur ce créneau");
            }
        }
    }

    // === MÉTHODES AVEC DTO ===

    public SeanceDTO convertToDTO(Seance seance) {
        if (seance == null) {
            return null;
        }
        return new SeanceDTO(
                seance.getId(),
                seance.getDateHeureDebut(),
                seance.getDateHeureFin(),
                seance.getSalle(),
                seance.getCours() != null ? seance.getCours().getCode() : null,
                seance.getCours() != null ? seance.getCours().getTitre() : null,
                seance.getFormateur() != null ? seance.getFormateur().getId() : null,
                seance.getFormateur() != null ? seance.getFormateur().getNom() : null,
                seance.getGroupe() != null ? seance.getGroupe().getId() : null,
                seance.getGroupe() != null ? seance.getGroupe().getNom() : null
        );
    }

    public Seance convertToEntity(SeanceDTO seanceDTO) {
        if (seanceDTO == null) {
            return null;
        }

        Seance seance = new Seance();
        seance.setId(seanceDTO.getId());
        seance.setDateHeureDebut(seanceDTO.getDateHeureDebut());
        seance.setDateHeureFin(seanceDTO.getDateHeureFin());
        seance.setSalle(seanceDTO.getSalle());

        if (seanceDTO.getCoursCode() != null) {
            Cours cours = coursRepository.findById(seanceDTO.getCoursCode())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + seanceDTO.getCoursCode()));
            seance.setCours(cours);
        }

        if (seanceDTO.getFormateurId() != null) {
            Formateur formateur = formateurRepository.findById(seanceDTO.getFormateurId())
                    .orElseThrow(() -> new RuntimeException("Formateur non trouvé avec l'id: " + seanceDTO.getFormateurId()));
            seance.setFormateur(formateur);
        }
        
        if (seanceDTO.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(seanceDTO.getGroupeId())
                    .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec l'id: " + seanceDTO.getGroupeId()));
            seance.setGroupe(groupe);
        }

        return seance;
    }

    public List<SeanceDTO> getAllSeancesDTO() {
        return seanceRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<SeanceDTO> getSeanceDTOById(Long id) {
        return seanceRepository.findById(id)
                .map(this::convertToDTO);
    }

    public SeanceDTO saveSeanceDTO(SeanceDTO seanceDTO) {
        Seance seance = convertToEntity(seanceDTO);
        Seance savedSeance = saveSeance(seance);
        SeanceDTO dto = convertToDTO(savedSeance);
        if (seanceDTO.getGroupeId() != null) {
            dto.setGroupeId(seanceDTO.getGroupeId());
            Groupe grp = groupeRepository.findById(seanceDTO.getGroupeId())
                    .orElse(null);
            dto.setGroupeNom(grp != null ? grp.getNom() : null);
        }
        return dto;
    }

    public SeanceDTO updateSeanceDTO(Long id, SeanceDTO seanceDTO) {
        Seance seanceDetails = convertToEntity(seanceDTO);
        Seance updatedSeance = updateSeance(id, seanceDetails);
        SeanceDTO dto = convertToDTO(updatedSeance);
        if (seanceDTO.getGroupeId() != null) {
            dto.setGroupeId(seanceDTO.getGroupeId());
            Groupe grp = groupeRepository.findById(seanceDTO.getGroupeId())
                    .orElse(null);
            dto.setGroupeNom(grp != null ? grp.getNom() : null);
        }
        return dto;
    }

    public List<SeanceDTO> getSeancesByCoursDTO(String coursCode) {
        return seanceRepository.findByCoursCode(coursCode)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SeanceDTO> getSeancesByFormateurDTO(Long formateurId) {
        return seanceRepository.findByFormateurId(formateurId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SeanceDTO> getSeancesByGroupeDTO(Long groupeId) {
        return seanceRepository.findByGroupeId(groupeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}