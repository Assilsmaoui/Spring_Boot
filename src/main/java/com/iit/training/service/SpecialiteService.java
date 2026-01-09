package com.iit.training.service;

import com.iit.training.entity.Specialite;
import com.iit.training.dto.SpecialiteDTO;
import com.iit.training.repository.SpecialiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class SpecialiteService {
    
    @Autowired
    private SpecialiteRepository specialiteRepository;
    
    // === MÉTHODES AVEC ENTITÉ ===
    
    public Specialite saveSpecialite(Specialite specialite) {
        if (specialiteRepository.findByNom(specialite.getNom()).isPresent()) {
            throw new RuntimeException("Une spécialité avec ce nom existe déjà");
        }
        return specialiteRepository.save(specialite);
    }
    
    public List<Specialite> getAllSpecialites() {
        return specialiteRepository.findAll();
    }
    
    public Optional<Specialite> getSpecialiteById(Long id) {
        return specialiteRepository.findById(id);
    }
    
    public Specialite updateSpecialite(Long id, Specialite specialiteDetails) {
        Specialite specialite = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée avec l'id: " + id));
        
        if (!specialite.getNom().equals(specialiteDetails.getNom()) && 
            specialiteRepository.findByNom(specialiteDetails.getNom()).isPresent()) {
            throw new RuntimeException("Ce nom de spécialité est déjà utilisé");
        }
        
        specialite.setNom(specialiteDetails.getNom());
        specialite.setDescription(specialiteDetails.getDescription());
        return specialiteRepository.save(specialite);
    }
    
    public void deleteSpecialite(Long id) {
        Specialite specialite = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée avec l'id: " + id));
        specialiteRepository.delete(specialite);
    }
    
    public List<Specialite> searchSpecialitesByNom(String nom) {
        return specialiteRepository.findByNomContainingIgnoreCase(nom);
    }
    
    // === MÉTHODES AVEC DTO ===
    
    public SpecialiteDTO convertToDTO(Specialite specialite) {
        if (specialite == null) {
            return null;
        }
        return new SpecialiteDTO(specialite.getId(), specialite.getNom(), specialite.getDescription());
    }
    
    public Specialite convertToEntity(SpecialiteDTO specialiteDTO) {
        if (specialiteDTO == null) {
            return null;
        }
        Specialite specialite = new Specialite();
        specialite.setId(specialiteDTO.getId());
        specialite.setNom(specialiteDTO.getNom());
        specialite.setDescription(specialiteDTO.getDescription());
        return specialite;
    }
    
    public List<SpecialiteDTO> getAllSpecialitesDTO() {
        return specialiteRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public Optional<SpecialiteDTO> getSpecialiteDTOById(Long id) {
        return specialiteRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public SpecialiteDTO saveSpecialiteDTO(SpecialiteDTO specialiteDTO) {
        if (specialiteRepository.findByNom(specialiteDTO.getNom()).isPresent()) {
            throw new RuntimeException("Une spécialité avec ce nom existe déjà");
        }
        
        Specialite specialite = convertToEntity(specialiteDTO);
        Specialite savedSpecialite = specialiteRepository.save(specialite);
        return convertToDTO(savedSpecialite);
    }
    
    public SpecialiteDTO updateSpecialiteDTO(Long id, SpecialiteDTO specialiteDTO) {
        Specialite specialite = specialiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Spécialité non trouvée avec l'id: " + id));
        
        if (!specialite.getNom().equals(specialiteDTO.getNom()) && 
            specialiteRepository.findByNom(specialiteDTO.getNom()).isPresent()) {
            throw new RuntimeException("Ce nom de spécialité est déjà utilisé");
        }
        
        specialite.setNom(specialiteDTO.getNom());
        specialite.setDescription(specialiteDTO.getDescription());
        Specialite updatedSpecialite = specialiteRepository.save(specialite);
        return convertToDTO(updatedSpecialite);
    }
    
    public List<SpecialiteDTO> searchSpecialitesByNomDTO(String nom) {
        return specialiteRepository.findByNomContainingIgnoreCase(nom)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}