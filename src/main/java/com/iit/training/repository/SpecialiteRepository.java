package com.iit.training.repository;

import com.iit.training.entity.Specialite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpecialiteRepository extends JpaRepository<Specialite, Long> {
    
    Optional<Specialite> findByNom(String nom);
    List<Specialite> findByNomContainingIgnoreCase(String nom);
}