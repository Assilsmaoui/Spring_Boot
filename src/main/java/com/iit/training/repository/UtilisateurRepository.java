// com.ilt.training.repository.UtilisateurRepository.java
package com.iit.training.repository;

import com.iit.training.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    
    // Trouver un utilisateur par son nom d'utilisateur
    Optional<Utilisateur> findByUsername(String username);
    
    // Vérifier si un utilisateur existe par nom d'utilisateur
    boolean existsByUsername(String username);
    
    // Trouver un utilisateur par email
    Optional<Utilisateur> findByEmail(String email);
    
    // Vérifier si un utilisateur existe par email
    boolean existsByEmail(String email);
    
    // Trouver tous les utilisateurs par rôle
    List<Utilisateur> findByRole(String role);
    
    // Trouver tous les utilisateurs actifs
    List<Utilisateur> findByEnabled(boolean enabled);
    
    // Rechercher des utilisateurs par nom d'utilisateur (like)
    List<Utilisateur> findByUsernameContainingIgnoreCase(String username);
    
    // Rechercher des utilisateurs par email (like)
    List<Utilisateur> findByEmailContainingIgnoreCase(String email);
    
    // Compter le nombre d'utilisateurs par rôle
    long countByRole(String role);
    
    // Compter le nombre d'utilisateurs actifs/inactifs
    long countByEnabled(boolean enabled);
    
    // Requête personnalisée pour trouver des utilisateurs avec un rôle spécifique et actifs
    @Query("SELECT u FROM Utilisateur u WHERE u.role = :role AND u.enabled = true ORDER BY u.username")
    List<Utilisateur> findActiveUsersByRole(@Param("role") String role);
    
    // Requête personnalisée pour la pagination des utilisateurs par rôle
    @Query("SELECT u FROM Utilisateur u WHERE u.role = :role")
    List<Utilisateur> findUsersByRoleWithPagination(
        @Param("role") String role,
        org.springframework.data.domain.Pageable pageable
    );
    
    // Requête pour vérifier les identifiants (utilisée pour l'authentification)
    @Query("SELECT u FROM Utilisateur u WHERE u.username = :username AND u.enabled = true")
    Optional<Utilisateur> findActiveUserByUsername(@Param("username") String username);
    
    // Trouver les utilisateurs créés après une certaine date
    @Query("SELECT u FROM Utilisateur u WHERE u.createdAt >= :date")
    List<Utilisateur> findUsersCreatedAfter(@Param("date") java.time.LocalDateTime date);
    
    // Mettre à jour le mot de passe d'un utilisateur
    @org.springframework.data.jpa.repository.Modifying
    @Query("UPDATE Utilisateur u SET u.password = :password WHERE u.id = :id")
    void updatePassword(@Param("id") Long id, @Param("password") String password);
    
    // Activer/désactiver un utilisateur
    @org.springframework.data.jpa.repository.Modifying
    @Query("UPDATE Utilisateur u SET u.enabled = :enabled WHERE u.id = :id")
    void updateUserStatus(@Param("id") Long id, @Param("enabled") boolean enabled);
    
    // Trouver les utilisateurs avec un rôle spécifique et contenant un terme dans le username ou email
    @Query("SELECT u FROM Utilisateur u WHERE u.role = :role AND " +
           "(LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Utilisateur> searchUsersByRole(
        @Param("role") String role, 
        @Param("searchTerm") String searchTerm
    );
    
    // Requête pour obtenir des statistiques d'utilisateurs par rôle
    @Query("SELECT u.role, COUNT(u) FROM Utilisateur u GROUP BY u.role")
    List<Object[]> countUsersByRole();
    
    // Trouver les utilisateurs par multiple rôles
    @Query("SELECT u FROM Utilisateur u WHERE u.role IN :roles ORDER BY u.username")
    List<Utilisateur> findUsersByRoles(@Param("roles") List<String> roles);
}