package com.iit.training.repository;

import com.iit.training.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {
    
    Optional<Etudiant> findByMatricule(String matricule);
    Optional<Etudiant> findByEmail(String email);
    Optional<Etudiant> findByUtilisateurId(Long utilisateurId);
    Optional<Etudiant> findByUtilisateurUsername(String username);
    List<Etudiant> findByNomContainingIgnoreCase(String nom);
    List<Etudiant> findByPrenomContainingIgnoreCase(String prenom);
}