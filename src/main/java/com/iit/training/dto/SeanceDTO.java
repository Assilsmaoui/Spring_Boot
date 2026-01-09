package com.iit.training.dto;

import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class SeanceDTO {
    private Long id;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeureDebut;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dateHeureFin;
    private String salle;
    private String coursCode; 
    private String coursTitre;
    private Long formateurId;
    private String formateurNom;
    private Long groupeId;
    private String groupeNom;
    
    // Constructeurs
    public SeanceDTO() {}
    
    public SeanceDTO(Long id, LocalDateTime dateHeureDebut, LocalDateTime dateHeureFin, String salle, 
                    String coursCode, String coursTitre, Long formateurId, String formateurNom, Long groupeId, String groupeNom) { 
        this.id = id;
        this.dateHeureDebut = dateHeureDebut;
        this.dateHeureFin = dateHeureFin;
        this.salle = salle;
        this.coursCode = coursCode;
        this.coursTitre = coursTitre;
        this.formateurId = formateurId;
        this.formateurNom = formateurNom;
        this.groupeId = groupeId;
        this.groupeNom = groupeNom;
    }
    
    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDateTime getDateHeureDebut() { return dateHeureDebut; }
    public void setDateHeureDebut(LocalDateTime dateHeureDebut) { this.dateHeureDebut = dateHeureDebut; }

    public LocalDateTime getDateHeureFin() { return dateHeureFin; }
    public void setDateHeureFin(LocalDateTime dateHeureFin) { this.dateHeureFin = dateHeureFin; }
    
    public String getSalle() { return salle; }
    public void setSalle(String salle) { this.salle = salle; }
    
    public String getCoursCode() { return coursCode; }
    public void setCoursCode(String coursCode) { this.coursCode = coursCode; }
    
    public String getCoursTitre() { return coursTitre; }
    public void setCoursTitre(String coursTitre) { this.coursTitre = coursTitre; }
    
    public Long getFormateurId() { return formateurId; }
    public void setFormateurId(Long formateurId) { this.formateurId = formateurId; }
    
    public String getFormateurNom() { return formateurNom; }
    public void setFormateurNom(String formateurNom) { this.formateurNom = formateurNom; }
    
    public Long getGroupeId() { return groupeId; }
    public void setGroupeId(Long groupeId) { this.groupeId = groupeId; }
    
    public String getGroupeNom() { return groupeNom; }
    public void setGroupeNom(String groupeNom) { this.groupeNom = groupeNom; }
    
    @Override
    public String toString() {
        return "SeanceDTO{" +
                "id=" + id +
                ", dateHeureDebut=" + dateHeureDebut +
                ", dateHeureFin=" + dateHeureFin +
                ", salle='" + salle + '\'' +
                ", coursCode='" + coursCode + '\'' +
                ", coursTitre='" + coursTitre + '\'' +
                ", formateurId=" + formateurId +
                ", formateurNom='" + formateurNom + '\'' +
                ", groupeId=" + groupeId +
                ", groupeNom='" + groupeNom + '\'' +
                '}';
    }
}