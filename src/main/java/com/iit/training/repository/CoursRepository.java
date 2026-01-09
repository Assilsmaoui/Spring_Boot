package com.iit.training.repository;

import com.iit.training.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CoursRepository extends JpaRepository<Cours, String> {

    List<Cours> findByTitreContainingIgnoreCase(String titre);

    List<Cours> findByFormateurId(Long formateurId);

    List<Cours> findBySpecialiteId(Long specialiteId);
}
