package com.iit.training.service;

import com.iit.training.entity.Inscription;
import com.iit.training.entity.Etudiant;
import com.iit.training.entity.Cours;
import com.iit.training.dto.InscriptionDTO;
import com.iit.training.repository.InscriptionRepository;
import com.iit.training.repository.EtudiantRepository;
import com.iit.training.repository.CoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class InscriptionService {
    
    @Autowired
    private InscriptionRepository inscriptionRepository;
    
    @Autowired
    private EtudiantRepository etudiantRepository;
    
    @Autowired
    private CoursRepository coursRepository;
    
    @Autowired
    private EmailService emailService;
    
    // === MÉTHODES AVEC ENTITÉ ===
    
    public Inscription saveInscription(Inscription inscription) {
        // Vérifier si l'étudiant est déjà inscrit à ce cours
        if (inscriptionRepository.findByEtudiantIdAndCoursCode(
                inscription.getEtudiant().getId(), 
                inscription.getCours().getCode()).isPresent()) {
            throw new RuntimeException("L'étudiant est déjà inscrit à ce cours");
        }
        
        // S'assurer que la date d'inscription est définie
        if (inscription.getDateInscription() == null) {
            inscription.setDateInscription(LocalDate.now());
        }
        
        // S'assurer que le statut est défini
        if (inscription.getStatut() == null) {
            inscription.setStatut(Inscription.StatutInscription.EN_ATTENTE);
        }
        
        return inscriptionRepository.save(inscription);
    }
    
    @Transactional(readOnly = true)
    public List<Inscription> getAllInscriptions() {
        return inscriptionRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public Optional<Inscription> getInscriptionById(Long id) {
        return inscriptionRepository.findById(id);
    }
    
    public Inscription updateInscription(Long id, Inscription inscriptionDetails) {
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'id: " + id));
        
        inscription.setDateInscription(inscriptionDetails.getDateInscription());
        inscription.setStatut(inscriptionDetails.getStatut());
        
        return inscriptionRepository.save(inscription);
    }
    
    public void deleteInscription(Long id) {
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'id: " + id));
        
        // Envoyer email de notification au formateur avant suppression
        try {
            if (inscription.getCours() != null && inscription.getEtudiant() != null) {
                Cours cours = inscription.getCours();
                Etudiant etudiant = inscription.getEtudiant();
                
                if (cours.getFormateur() != null) {
                    String formateurEmail = cours.getFormateur().getEmail() != null ? cours.getFormateur().getEmail() : "formateur@exemple.com";
                    String formateurName = cours.getFormateur().getNom();
                    String studentName = etudiant.getNom() + " " + etudiant.getPrenom();
                    emailService.notifyFormateurInscription(formateurEmail, formateurName, studentName, cours.getTitre(), false);
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email de désinscription: " + e.getMessage());
        }
        
        inscriptionRepository.delete(inscription);
    }
    
    @Transactional(readOnly = true)
    public List<Inscription> getInscriptionsByEtudiant(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId);
    }
    
    @Transactional(readOnly = true)
    public List<Inscription> getInscriptionsByCours(String coursCode) {
        return inscriptionRepository.findByCoursCode(coursCode);
    }
    
    public Inscription confirmerInscription(Long id) {
        System.out.println("=== TENTATIVE DE CONFIRMATION INSCRIPTION ID: " + id + " ===");
        
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'id: " + id));
        
        System.out.println("Inscription trouvée - Statut actuel: " + inscription.getStatut());
        System.out.println("Étudiant ID: " + (inscription.getEtudiant() != null ? inscription.getEtudiant().getId() : "NULL"));
        System.out.println("Cours Code: " + (inscription.getCours() != null ? inscription.getCours().getCode() : "NULL"));
        
        // Forcer le rechargement des entités si nécessaire
        if (inscription.getEtudiant() != null) {
            Etudiant etudiant = etudiantRepository.findById(inscription.getEtudiant().getId()).orElse(null);
            inscription.setEtudiant(etudiant);
            System.out.println("Étudiant rechargé: " + (etudiant != null ? etudiant.getNom() + " " + etudiant.getPrenom() : "NULL"));
            System.out.println("Email étudiant: " + (etudiant != null ? etudiant.getEmail() : "NULL"));
        }
        
        if (inscription.getCours() != null) {
            Cours cours = coursRepository.findById(inscription.getCours().getCode()).orElse(null);
            inscription.setCours(cours);
            System.out.println("Cours rechargé: " + (cours != null ? cours.getTitre() : "NULL"));
        }
        
        inscription.setStatut(Inscription.StatutInscription.CONFIRMEE);
        System.out.println("Statut changé vers: " + inscription.getStatut());
        
        // Sauvegarder d'abord
        Inscription savedInscription = inscriptionRepository.save(inscription);
        System.out.println("Inscription sauvegardée avec succès");
        
        // Envoyer email de confirmation à l'étudiant
        try {
            if (savedInscription.getEtudiant() != null && savedInscription.getCours() != null) {
                String studentEmail = savedInscription.getEtudiant().getEmail();
                String studentName = savedInscription.getEtudiant().getNom() + " " + savedInscription.getEtudiant().getPrenom();
                String courseTitle = savedInscription.getCours().getTitre();
                
                System.out.println("=== PRÉPARATION EMAIL ===");
                System.out.println("Email étudiant: " + studentEmail);
                System.out.println("Nom étudiant: " + studentName);
                System.out.println("Cours: " + courseTitle);
                
                if (studentEmail == null || studentEmail.trim().isEmpty()) {
                    System.err.println("ERREUR: Email de l'étudiant est null ou vide!");
                    studentEmail = "etudiant@exemple.com"; // Email par défaut
                }
                
                String subject = "Confirmation d'inscription acceptée - " + courseTitle;
                String body = String.format(
                    "Cher/Chère %s,\n\n" +
                    "Nous avons le plaisir de vous informer que votre inscription au cours \"%s\" a été CONFIRMÉE.\n\n" +
                    "Vous pouvez maintenant participer activement à ce cours.\n\n" +
                    "Nous vous remercions de votre confiance et vous souhaitons bon courage pour votre formation.\n\n" +
                    "Cordialement,\n" +
                    "L'équipe administrative du centre de formation",
                    studentName, courseTitle
                );
                
                System.out.println("Envoi de l'email...");
                emailService.sendEmail(studentEmail, subject, body);
                System.out.println("=== EMAIL DE CONFIRMATION ENVOYÉ AVEC SUCCÈS ===");
            } else {
                System.err.println("ERREUR: étudiant ou cours null après sauvegarde");
                if (savedInscription.getEtudiant() == null) System.err.println("Étudiant est null");
                if (savedInscription.getCours() == null) System.err.println("Cours est null");
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email de confirmation: " + e.getMessage());
            e.printStackTrace();
        }
        
        return savedInscription;
    }
    
    public Inscription annulerInscription(Long id) {
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'id: " + id));
        inscription.setStatut(Inscription.StatutInscription.ANNULEE);
        return inscriptionRepository.save(inscription);
    }
    
    // === MÉTHODES AVEC DTO ===
    
    @Transactional(readOnly = true)
    public InscriptionDTO convertToDTO(Inscription inscription) {
        if (inscription == null) {
            return null;
        }
        
        return new InscriptionDTO(
            inscription.getId(),
            inscription.getDateInscription(),
            inscription.getEtudiant() != null ? inscription.getEtudiant().getId() : null,
            inscription.getEtudiant() != null ? inscription.getEtudiant().getNom() + " " + inscription.getEtudiant().getPrenom() : null,
            inscription.getEtudiant() != null ? inscription.getEtudiant().getMatricule() : null,
            inscription.getCours() != null ? inscription.getCours().getCode() : null,
            inscription.getCours() != null ? inscription.getCours().getTitre() : null,
            inscription.getStatut()
        );
    }
    
    public Inscription convertToEntity(InscriptionDTO inscriptionDTO) {
        if (inscriptionDTO == null) {
            return null;
        }
        
        Inscription inscription = new Inscription();
        inscription.setId(inscriptionDTO.getId());
        inscription.setDateInscription(inscriptionDTO.getDateInscription() != null ? 
            inscriptionDTO.getDateInscription() : LocalDate.now());
        inscription.setStatut(inscriptionDTO.getStatut() != null ? 
            inscriptionDTO.getStatut() : Inscription.StatutInscription.EN_ATTENTE);
        
        // Charger les entités associées
        if (inscriptionDTO.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(inscriptionDTO.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + inscriptionDTO.getEtudiantId()));
            inscription.setEtudiant(etudiant);
        }
        
        if (inscriptionDTO.getCoursCode() != null) {
            Cours cours = coursRepository.findById(inscriptionDTO.getCoursCode())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + inscriptionDTO.getCoursCode()));
            inscription.setCours(cours);
        }
        
        return inscription;
    }
    
    @Transactional(readOnly = true)
    public List<InscriptionDTO> getAllInscriptionsDTO() {
        return inscriptionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public Optional<InscriptionDTO> getInscriptionDTOById(Long id) {
        return inscriptionRepository.findById(id)
                .map(this::convertToDTO);
    }
    
    public InscriptionDTO saveInscriptionDTO(InscriptionDTO inscriptionDTO) {
        // Validation des données
        if (inscriptionDTO.getEtudiantId() == null) {
            throw new RuntimeException("L'étudiant est obligatoire");
        }
        if (inscriptionDTO.getCoursCode() == null || inscriptionDTO.getCoursCode().trim().isEmpty()) {
            throw new RuntimeException("Le cours est obligatoire");
        }
        
        // Vérifier si l'inscription existe déjà
        if (inscriptionRepository.existsByEtudiantIdAndCoursCode(
                inscriptionDTO.getEtudiantId(), inscriptionDTO.getCoursCode())) {
            throw new RuntimeException("Cet étudiant est déjà inscrit à ce cours");
        }
        
        // Créer l'entité Inscription avec toutes les données requises
        Inscription inscription = new Inscription();
        
        // Définir la date d'inscription (aujourd'hui si non fournie)
        inscription.setDateInscription(
            inscriptionDTO.getDateInscription() != null ? 
            inscriptionDTO.getDateInscription() : LocalDate.now()
        );
        
        // Définir le statut (EN_ATTENTE par défaut si non fourni)
        inscription.setStatut(
            inscriptionDTO.getStatut() != null ? 
            inscriptionDTO.getStatut() : Inscription.StatutInscription.EN_ATTENTE
        );
        
        // Charger et assigner l'étudiant
        Etudiant etudiant = etudiantRepository.findById(inscriptionDTO.getEtudiantId())
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé avec l'id: " + inscriptionDTO.getEtudiantId()));
        inscription.setEtudiant(etudiant);
        
        // Charger et assigner le cours
        Cours cours = coursRepository.findById(inscriptionDTO.getCoursCode())
                .orElseThrow(() -> new RuntimeException("Cours non trouvé avec le code: " + inscriptionDTO.getCoursCode()));
        inscription.setCours(cours);
        
        // Sauvegarder l'inscription
        Inscription savedInscription = inscriptionRepository.save(inscription);
        
        // Envoyer les emails de notification
        try {
            // Email à l'étudiant
            String studentEmail = etudiant.getEmail() != null ? etudiant.getEmail() : "etudiant@exemple.com";
            String studentName = etudiant.getNom() + " " + etudiant.getPrenom();
            emailService.notifyStudentInscription(studentEmail, studentName, cours.getTitre());
            
            // Email au formateur
            if (cours.getFormateur() != null) {
                String formateurEmail = cours.getFormateur().getEmail() != null ? cours.getFormateur().getEmail() : "formateur@exemple.com";
                String formateurName = cours.getFormateur().getNom();
                emailService.notifyFormateurInscription(formateurEmail, formateurName, studentName, cours.getTitre(), true);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi des emails: " + e.getMessage());
        }
        
        // Retourner le DTO
        return convertToDTO(savedInscription);
    }
    
    public InscriptionDTO updateInscriptionDTO(Long id, InscriptionDTO inscriptionDTO) {
        Inscription inscription = inscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscription non trouvée avec l'id: " + id));
        
        // Mettre à jour les champs
        if (inscriptionDTO.getDateInscription() != null) {
            inscription.setDateInscription(inscriptionDTO.getDateInscription());
        }
        
        if (inscriptionDTO.getStatut() != null) {
            inscription.setStatut(inscriptionDTO.getStatut());
        }
        
        // Mettre à jour les relations si fournies
        if (inscriptionDTO.getEtudiantId() != null) {
            Etudiant etudiant = etudiantRepository.findById(inscriptionDTO.getEtudiantId())
                    .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
            inscription.setEtudiant(etudiant);
        }
        
        if (inscriptionDTO.getCoursCode() != null) {
            Cours cours = coursRepository.findById(inscriptionDTO.getCoursCode())
                    .orElseThrow(() -> new RuntimeException("Cours non trouvé"));
            inscription.setCours(cours);
        }
        
        Inscription updatedInscription = inscriptionRepository.save(inscription);
        return convertToDTO(updatedInscription);
    }
    
    @Transactional(readOnly = true)
    public List<InscriptionDTO> getInscriptionsByEtudiantDTO(Long etudiantId) {
        return inscriptionRepository.findByEtudiantId(etudiantId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<InscriptionDTO> getInscriptionsByCoursDTO(String coursCode) {
        return inscriptionRepository.findByCoursCode(coursCode)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Méthode utilitaire pour créer une inscription directement
    public InscriptionDTO createInscription(Long etudiantId, String coursCode) {
        InscriptionDTO inscriptionDTO = new InscriptionDTO();
        inscriptionDTO.setEtudiantId(etudiantId);
        inscriptionDTO.setCoursCode(coursCode);
        // La date et le statut seront définis par défaut dans saveInscriptionDTO
        
        return saveInscriptionDTO(inscriptionDTO);
    }
}