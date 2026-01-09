package com.iit.training.dto;

import com.iit.training.entity.Inscription;
import java.time.LocalDate;

public class InscriptionDTO {
    private Long id;
    private LocalDate dateInscription;
    private Long etudiantId;
    private String etudiantNom;
    private String etudiantMatricule;
    private String coursCode;
    private String coursTitre;
    private Inscription.StatutInscription statut;
    
    // Constructeurs
    public InscriptionDTO() {}
    
    public InscriptionDTO(Long id, LocalDate dateInscription, Long etudiantId, String etudiantNom, 
                         String etudiantMatricule, String coursCode, String coursTitre, 
                         Inscription.StatutInscription statut) {
        this.id = id;
        this.dateInscription = dateInscription;
        this.etudiantId = etudiantId;
        this.etudiantNom = etudiantNom;
        this.etudiantMatricule = etudiantMatricule;
        this.coursCode = coursCode;
        this.coursTitre = coursTitre;
        this.statut = statut;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDate getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDate dateInscription) { this.dateInscription = dateInscription; }
    
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    
    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
    
    public String getEtudiantMatricule() { return etudiantMatricule; }
    public void setEtudiantMatricule(String etudiantMatricule) { this.etudiantMatricule = etudiantMatricule; }
    
    public String getCoursCode() { return coursCode; }
    public void setCoursCode(String coursCode) { this.coursCode = coursCode; }
    
    public String getCoursTitre() { return coursTitre; }
    public void setCoursTitre(String coursTitre) { this.coursTitre = coursTitre; }
    
    public Inscription.StatutInscription getStatut() { return statut; }
    public void setStatut(Inscription.StatutInscription statut) { this.statut = statut; }
    
    @Override
    public String toString() {
        return "InscriptionDTO{" +
                "id=" + id +
                ", dateInscription=" + dateInscription +
                ", etudiantId=" + etudiantId +
                ", etudiantNom='" + etudiantNom + '\'' +
                ", etudiantMatricule='" + etudiantMatricule + '\'' +
                ", coursCode='" + coursCode + '\'' +
                ", coursTitre='" + coursTitre + '\'' +
                ", statut=" + statut +
                '}';
    }
}