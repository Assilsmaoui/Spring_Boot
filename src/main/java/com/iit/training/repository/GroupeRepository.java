package com.iit.training.repository;

//com.iittraining.repository.GroupeRepository

import com.iit.training.entity.Groupe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupeRepository extends JpaRepository<Groupe, Long> {
 
 Optional<Groupe> findByNom(String nom);
 
 // CORRECTION: Recherche des groupes par code de cours

 
 // Recherche des groupes contenant un nom spécifique
 List<Groupe> findByNomContainingIgnoreCase(String nom);
 @Query("SELECT g FROM Groupe g JOIN g.etudiants e WHERE e.id = :etudiantId")
 Optional<Groupe> findByEtudiantId(@Param("etudiantId") Long etudiantId);
 
 @Query("SELECT g FROM Groupe g JOIN g.cours c WHERE c.code = :coursCode")
 List<Groupe> findByCoursCode(@Param("coursCode") String coursCode);
 
 boolean existsByNom(String nom);
}