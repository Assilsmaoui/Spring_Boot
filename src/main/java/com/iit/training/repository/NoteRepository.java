package com.iit.training.repository;

import com.iit.training.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Note entity
 */
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    /**
     * Find notes by etudiant id
     *
     * @param etudiantId etudiant id
     * @return list of notes
     */
    List<Note> findByEtudiantId(Long etudiantId);

    /**
     * Find notes by cours code
     *
     * @param coursCode cours code
     * @return list of notes
     */
    List<Note> findByCoursCode(String coursCode);

    /**
     * Find notes by etudiant id and cours code
     *
     * @param etudiantId etudiant id
     * @param coursCode  cours code
     * @return list of notes
     */
    List<Note> findByEtudiantIdAndCoursCode(Long etudiantId, String coursCode);

    /**
     * Find note by etudiant id, cours code and date evaluation
     *
     * @param etudiantId    etudiant id
     * @param coursCode     cours code
     * @param dateEvaluation date evaluation
     * @return optional note
     */
    Optional<Note> findByEtudiantIdAndCoursCodeAndDateEvaluation(Long etudiantId, String coursCode, LocalDate dateEvaluation);

    /**
     * Check if note exists by etudiant id, cours code and date evaluation
     *
     * @param etudiantId    etudiant id
     * @param coursCode     cours code
     * @param dateEvaluation date evaluation
     * @return true if note exists, false otherwise
     */
    boolean existsByEtudiantIdAndCoursCodeAndDateEvaluation(Long etudiantId, String coursCode, LocalDate dateEvaluation);

    /**
     * Find notes by valeur between min and max
     *
     * @param min min valeur
     * @param max max valeur
     * @return list of notes
     */
    List<Note> findByValeurBetween(Double min, Double max);

    /**
     * Count notes by cours code
     *
     * @param coursCode cours code
     * @return count of notes
     */
    long countByCoursCode(String coursCode);

    /**
     * Get course success stats
     *
     * @param seuil seuil value
     * @return list of course success stats
     */
    @Query("""
        SELECT n.cours.titre,
               COUNT(n),
               SUM(CASE WHEN n.valeur >= :seuil THEN 1 ELSE 0 END)
        FROM Note n
        GROUP BY n.cours.titre
        ORDER BY n.cours.titre
    """)
    List<Object[]> getCourseSuccessStats(@Param("seuil") double seuil);
}