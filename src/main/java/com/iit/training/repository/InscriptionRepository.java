package com.iit.training.repository;

import com.iit.training.entity.Inscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository pour les opérations de base de données sur les inscriptions.
 */
@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long> {

    /**
     * Récupère les inscriptions d'un étudiant par son ID.
     *
     * @param etudiantId l'ID de l'étudiant
     * @return la liste des inscriptions de l'étudiant
     */
    List<Inscription> findByEtudiantId(Long etudiantId);

    /**
     * Récupère les inscriptions d'un cours par son code.
     *
     * @param coursCode le code du cours
     * @return la liste des inscriptions du cours
     */
    List<Inscription> findByCoursCode(String coursCode);

    /**
     * Récupère les inscriptions par statut.
     *
     * @param statut le statut des inscriptions
     * @return la liste des inscriptions avec le statut spécifié
     */
    List<Inscription> findByStatut(Inscription.StatutInscription statut);

    /**
     * Récupère une inscription par l'ID de l'étudiant et le code du cours.
     *
     * @param etudiantId l'ID de l'étudiant
     * @param coursCode  le code du cours
     * @return l'inscription de l'étudiant pour le cours spécifié
     */
    Optional<Inscription> findByEtudiantIdAndCoursCode(Long etudiantId, String coursCode);

    /**
     * Vérifie si une inscription existe pour un étudiant et un cours spécifiés.
     *
     * @param etudiantId l'ID de l'étudiant
     * @param coursCode  le code du cours
     * @return true si l'inscription existe, false sinon
     */
    boolean existsByEtudiantIdAndCoursCode(Long etudiantId, String coursCode);

    /**
     * Compte le nombre d'inscriptions pour un cours spécifié.
     *
     * @param coursCode le code du cours
     * @return le nombre d'inscriptions pour le cours
     */
    long countByCoursCode(String coursCode);

    /**
     * Compte le nombre d'inscriptions pour un cours et un statut spécifiés.
     *
     * @param coursCode le code du cours
     * @param statut    le statut des inscriptions
     * @return le nombre d'inscriptions pour le cours et le statut
     */
    long countByCoursCodeAndStatut(String coursCode, Inscription.StatutInscription statut);

    /**
     * Compte le nombre d'inscriptions par statut.
     *
     * @param statut le statut des inscriptions
     * @return le nombre d'inscriptions avec le statut spécifié
     */
    long countByStatut(Inscription.StatutInscription statut);

    /**
     * Compte le nombre d'inscriptions par date entre deux dates spécifiées.
     *
     * @param start la date de début
     * @param end   la date de fin
     * @return la liste des comptes d'inscriptions par date
     */
    @Query("SELECT i.dateInscription, COUNT(i) FROM Inscription i WHERE i.dateInscription BETWEEN :start AND :end GROUP BY i.dateInscription ORDER BY i.dateInscription")
    List<Object[]> countByDateBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}