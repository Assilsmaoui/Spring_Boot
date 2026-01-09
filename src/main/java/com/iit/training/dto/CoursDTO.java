package com.iit.training.dto;

public class CoursDTO {
    private String code;
    private String titre;
    private String description;
    
    private Integer coefficient;
    private Integer semestre;

    private Long formateurId;
    private String formateurNom;

    private Long specialiteId;
    private String specialiteNom;

    public CoursDTO() {}

    public CoursDTO(String code, String titre, String description) {
        this.code = code;
        this.titre = titre;
        this.description = description;
    }

    // Getters & Setters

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

    public Long getFormateurId() { return formateurId; }
    public void setFormateurId(Long formateurId) { this.formateurId = formateurId; }

    public String getFormateurNom() { return formateurNom; }
    public void setFormateurNom(String formateurNom) { this.formateurNom = formateurNom; }

    public Long getSpecialiteId() { return specialiteId; }
    public void setSpecialiteId(Long specialiteId) { this.specialiteId = specialiteId; }

    public String getSpecialiteNom() { return specialiteNom; }
    public void setSpecialiteNom(String specialiteNom) { this.specialiteNom = specialiteNom; }
}
