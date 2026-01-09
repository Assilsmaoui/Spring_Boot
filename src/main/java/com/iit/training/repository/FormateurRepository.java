package com.iit.training.repository;

import com.iit.training.entity.Formateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FormateurRepository extends JpaRepository<Formateur, Long> {
    
    Optional<Formateur> findByEmail(String email);
    Optional<Formateur> findByUtilisateurId(Long utilisateurId);
    Optional<Formateur> findByUtilisateurUsername(String username);
    List<Formateur> findByNomContainingIgnoreCase(String nom);
    List<Formateur> findBySpecialiteContainingIgnoreCase(String specialite);
}