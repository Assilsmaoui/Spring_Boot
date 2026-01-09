package com.iit.training.service;

import com.iit.training.entity.Etudiant;
import com.iit.training.entity.Note;
import com.iit.training.entity.Cours;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.io.font.constants.StandardFonts;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PDFBulletinService {
    
    @Autowired
    private NoteService noteService;
    
    @Autowired
    private EtudiantService etudiantService;
    
    public byte[] generateBulletinPDF(Long etudiantId) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        
        // Récupérer les informations de l'étudiant
        Etudiant etudiant = etudiantService.getEtudiantById(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant non trouvé"));
        
        // Récupérer les notes de l'étudiant
        List<Note> notes = noteService.getNotesByEtudiant(etudiantId);
        
        // Calculer la moyenne générale
        Double moyenneGenerale = noteService.calculerMoyenneGeneraleEtudiant(etudiantId);
        
        // Créer le document PDF
        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);
        
        try {
            // Police
            PdfFont font = PdfFontFactory.createFont(StandardFonts.HELVETICA);
            
            // En-tête
            Paragraph title = new Paragraph("BULLETIN DE NOTES")
                    .setFont(font)
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            // Informations étudiant
            Paragraph etudiantInfo = new Paragraph()
                    .setFont(font)
                    .setFontSize(12)
                    .add(new Text("Nom: ").setBold())
                    .add(etudiant.getNom() + " " + etudiant.getPrenom() + "\n")
                    .add(new Text("Matricule: ").setBold())
                    .add(etudiant.getMatricule() + "\n")
                    .add(new Text("Email: ").setBold())
                    .add(etudiant.getEmail() + "\n")
                    .add(new Text("Date: ").setBold())
                    .add(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n");
            document.add(etudiantInfo);
            
            // Espace
            document.add(new Paragraph(" ").setMarginBottom(10));
            
            // Tableau des notes
            Table table = new Table(UnitValue.createPercentArray(new float[]{20, 40, 15, 15, 10}))
                    .useAllAvailableWidth();
            
            // En-tête tableau
            table.addHeaderCell(createCell("Code Cours", font, true));
            table.addHeaderCell(createCell("Titre Cours", font, true));
            table.addHeaderCell(createCell("Note", font, true));
            table.addHeaderCell(createCell("Coefficient", font, true));
            table.addHeaderCell(createCell("Mention", font, true));
            
            // Données tableau
            for (Note note : notes) {
                Cours cours = note.getCours();
                if (cours != null) {
                    table.addCell(createCell(cours.getCode(), font, false));
                    table.addCell(createCell(cours.getTitre(), font, false));
                    table.addCell(createCell(String.valueOf(note.getValeur()), font, false));
                    table.addCell(createCell(String.valueOf(cours.getCoefficient()), font, false));
                    table.addCell(createCell(getMention(note.getValeur()), font, false));
                }
            }
            
            document.add(table);
            
            // Espace
            document.add(new Paragraph(" ").setMarginBottom(20));
            
            // Moyenne générale
            if (moyenneGenerale != null) {
                Paragraph moyenne = new Paragraph()
                        .setFont(font)
                        .setFontSize(14)
                        .setBold()
                        .add("MOYENNE GÉNÉRALE: " + String.format("%.2f", moyenneGenerale) + "/20")
                        .add(" - " + getMention(moyenneGenerale));
                document.add(moyenne);
            }
            
            // Espace
            document.add(new Paragraph(" ").setMarginBottom(30));
            
            // Signature
            Paragraph signature = new Paragraph()
                    .setFont(font)
                    .setFontSize(12)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .add("Le Directeur\n")
                    .add("_________________\n")
                    .add("Centre de Formation");
            document.add(signature);
            
        } finally {
            document.close();
        }
        
        return outputStream.toByteArray();
    }
    
    private Cell createCell(String text, PdfFont font, boolean isHeader) {
        Cell cell = new Cell()
                .add(new Paragraph(text).setFont(font))
                .setPadding(5);
        
        if (isHeader) {
            cell.setBold();
            cell.setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY);
        }
        
        return cell;
    }
    
    private String getMention(double note) {
        if (note >= 16) return "Excellent";
        if (note >= 14) return "Très Bien";
        if (note >= 12) return "Bien";
        if (note >= 10) return "Passable";
        return "Insuffisant";
    }
}
