package com.iit.training.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cours")
public class Cours {
    
    @Id
    private String code;
    
    @Column(nullable = false)
    private String titre;
    
    @Column(length = 1000)
    private String description;
    
    @Column(nullable = false)
    private Integer coefficient;
    
    @Column(nullable = false)
    private Integer semestre;
    
    // Relations
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "formateur_id")
    private Formateur formateur;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialite_id")
    private Specialite specialite;
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Inscription> inscriptions = new ArrayList<>();
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Note> notes = new ArrayList<>();
    
    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Seance> seances = new ArrayList<>();
    
    // CORRECTION: Relation Many-to-Many avec table de liaison (côté inverse)
    @ManyToMany(mappedBy = "cours", fetch = FetchType.LAZY)
    private List<Groupe> groupes = new ArrayList<>();
    
    // Constructeurs
    public Cours() {}
    
    public Cours(String code, String titre, String description) {
        this.code = code;
        this.titre = titre;
        this.description = description;
    }
    
    public Cours(String code, String titre, String description, Formateur formateur, Specialite specialite) {
        this(code, titre, description);
        this.formateur = formateur;
        this.specialite = specialite;
    }
    
    // Getters et Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getCoefficient() { return coefficient; }
    public void setCoefficient(Integer coefficient) { this.coefficient = coefficient; }
    
    public Integer getSemestre() { return semestre; }
    public void setSemestre(Integer semestre) { this.semestre = semestre; }
    
    public Formateur getFormateur() { return formateur; }
    public void setFormateur(Formateur formateur) { this.formateur = formateur; }
    
    public Specialite getSpecialite() { return specialite; }
    public void setSpecialite(Specialite specialite) { this.specialite = specialite; }
    
    public List<Inscription> getInscriptions() { return inscriptions; }
    public void setInscriptions(List<Inscription> inscriptions) { this.inscriptions = inscriptions; }
    
    public List<Note> getNotes() { return notes; }
    public void setNotes(List<Note> notes) { this.notes = notes; }
    
    public List<Seance> getSeances() { return seances; }
    public void setSeances(List<Seance> seances) { this.seances = seances; }
    
    // CORRECTION: Getter et Setter pour groupes
    public List<Groupe> getGroupes() { return groupes; }
    public void setGroupes(List<Groupe> groupes) { this.groupes = groupes; }
    
    // Méthodes utilitaires
    public void addInscription(Inscription inscription) {
        inscriptions.add(inscription);
        inscription.setCours(this);
    }
    
    public void removeInscription(Inscription inscription) {
        inscriptions.remove(inscription);
        inscription.setCours(null);
    }
    
    public void addNote(Note note) {
        notes.add(note);
        note.setCours(this);
    }
    
    public void removeNote(Note note) {
        notes.remove(note);
        note.setCours(null);
    }
    
    public void addSeance(Seance seance) {
        seances.add(seance);
        seance.setCours(this);
    }
    
    public void removeSeance(Seance seance) {
        seances.remove(seance);
        seance.setCours(null);
    }
    
    // CORRECTION: Méthodes utilitaires pour les groupes (Many-to-Many)
    public void addGroupe(Groupe groupe) {
        this.groupes.add(groupe);
        groupe.getCours().add(this);
    }
    
    public void removeGroupe(Groupe groupe) {
        this.groupes.remove(groupe);
        groupe.getCours().remove(this);
    }
    
    // Méthode pour obtenir le nombre d'étudiants inscrits
    public int getNombreInscriptions() {
        return inscriptions != null ? inscriptions.size() : 0;
    }
    
    // Méthode pour obtenir le nombre de groupes associés
    public int getNombreGroupes() {
        return groupes != null ? groupes.size() : 0;
    }
    
    @Override
    public String toString() {
        return "Cours{" +
                "code='" + code + '\'' +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", formateur=" + (formateur != null ? formateur.getNom() : "null") +
                ", specialite=" + (specialite != null ? specialite.getNom() : "null") +
                ", nombreInscriptions=" + getNombreInscriptions() +
                ", nombreGroupes=" + getNombreGroupes() +
                '}';
    }
}