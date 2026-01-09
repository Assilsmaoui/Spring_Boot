package com.iit.training.repository;

import com.iit.training.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {

    @Query("SELECT s FROM Seance s WHERE s.cours.code = :coursCode")
    List<Seance> findByCoursCode(@Param("coursCode") String coursCode);

    @Query("SELECT s FROM Seance s WHERE s.formateur.id = :formateurId")
    List<Seance> findByFormateurId(@Param("formateurId") Long formateurId);

    @Query("SELECT s FROM Seance s JOIN s.cours.groupes g WHERE g.id = :groupeId ORDER BY s.dateHeureDebut")
    List<Seance> findByGroupeId(@Param("groupeId") Long groupeId);

    List<Seance> findBySalleContainingIgnoreCase(String salle);

    @Query("SELECT s FROM Seance s WHERE s.dateHeureDebut BETWEEN :start AND :end")
    List<Seance> findByDateHeureDebutBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Conflits par chevauchement
    @Query("SELECT s FROM Seance s WHERE s.formateur.id = :formateurId AND s.dateHeureDebut < :fin AND s.dateHeureFin > :debut")
    List<Seance> findConflitsFormateur(@Param("formateurId") Long formateurId,
                                      @Param("debut") LocalDateTime debut,
                                      @Param("fin") LocalDateTime fin);

    @Query("SELECT s FROM Seance s WHERE lower(s.salle) = lower(:salle) AND s.dateHeureDebut < :fin AND s.dateHeureFin > :debut")
    List<Seance> findConflitsSalle(@Param("salle") String salle,
                                  @Param("debut") LocalDateTime debut,
                                  @Param("fin") LocalDateTime fin);

    @Query("SELECT DISTINCT s FROM Seance s JOIN s.cours.groupes g WHERE g.id IN :groupeIds AND s.dateHeureDebut < :fin AND s.dateHeureFin > :debut")
    List<Seance> findConflitsGroupes(@Param("groupeIds") List<Long> groupeIds,
                                    @Param("debut") LocalDateTime debut,
                                    @Param("fin") LocalDateTime fin);
}