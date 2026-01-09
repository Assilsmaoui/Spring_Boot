package com.iit.training.dto;

import java.time.LocalDate;

public class NoteDTO {
    private Long id;
    private Double valeur;
    private Long etudiantId;
    private String etudiantNom;
    private String etudiantMatricule;
    private String coursCode;
    private String coursTitre;
    private LocalDate dateEvaluation;
    private String appreciation;
    
    // Constructeurs
    public NoteDTO() {}
    
    public NoteDTO(Long id, Double valeur, Long etudiantId, String etudiantNom, 
                   String etudiantMatricule, String coursCode, String coursTitre, 
                   LocalDate dateEvaluation) {
        this.id = id;
        this.valeur = valeur;
        this.etudiantId = etudiantId;
        this.etudiantNom = etudiantNom;
        this.etudiantMatricule = etudiantMatricule;
        this.coursCode = coursCode;
        this.coursTitre = coursTitre;
        this.dateEvaluation = dateEvaluation;
        this.appreciation = calculerAppreciation(valeur);
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { 
        this.valeur = valeur;
        this.appreciation = calculerAppreciation(valeur);
    }
    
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
    
    public LocalDate getDateEvaluation() { return dateEvaluation; }
    public void setDateEvaluation(LocalDate dateEvaluation) { this.dateEvaluation = dateEvaluation; }
    
    public String getAppreciation() { return appreciation; }
    public void setAppreciation(String appreciation) { this.appreciation = appreciation; }
    
    // Méthode pour calculer l'appréciation
    private String calculerAppreciation(Double valeur) {
        if (valeur == null) return "Non noté";
        if (valeur >= 16) return "Très Bien";
        if (valeur >= 14) return "Bien";
        if (valeur >= 12) return "Assez Bien";
        if (valeur >= 10) return "Passable";
        return "Insuffisant";
    }
    
    @Override
    public String toString() {
        return "NoteDTO{" +
                "id=" + id +
                ", valeur=" + valeur +
                ", etudiantId=" + etudiantId +
                ", etudiantNom='" + etudiantNom + '\'' +
                ", etudiantMatricule='" + etudiantMatricule + '\'' +
                ", coursCode='" + coursCode + '\'' +
                ", coursTitre='" + coursTitre + '\'' +
                ", dateEvaluation=" + dateEvaluation +
                ", appreciation='" + appreciation + '\'' +
                '}';
    }
}