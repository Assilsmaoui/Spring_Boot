package com.iit.training.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@trainingcenter.com");
            
            mailSender.send(message);
            
            System.out.println("=== RÉEL EMAIL ENVOYÉ ===");
            System.out.println("To: " + to);
            System.out.println("Subject: " + subject);
            System.out.println("Body: " + body);
            System.out.println("========================");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void notifyStudentInscription(String studentEmail, String studentName, String courseTitle) {
        String subject = "Confirmation d'inscription - " + courseTitle;
        String body = String.format(
            "Cher/Chère %s,\n\n" +
            "Nous vous confirmons votre inscription au cours : %s\n\n" +
            "Votre inscription a été enregistrée avec succès dans notre système.\n\n" +
            "Cordialement,\n" +
            "L'équipe administrative du centre de formation",
            studentName, courseTitle
        );
        
        sendEmail(studentEmail, subject, body);
    }
    
    public void notifyFormateurInscription(String formateurEmail, String formateurName, String studentName, String courseTitle, boolean isInscription) {
        String action = isInscription ? "inscription" : "désinscription";
        String subject = "Notification " + action + " - " + courseTitle;
        String body = String.format(
            "Cher/Chère %s,\n\n" +
            "Nous vous informons que l'étudiant(e) %s s'est %s(e) à votre cours : %s\n\n" +
            "Vous pouvez consulter la liste des étudiants inscrits via votre espace.\n\n" +
            "Cordialement,\n" +
            "L'équipe administrative du centre de formation",
            formateurName, studentName, action, courseTitle
        );
        
        sendEmail(formateurEmail, subject, body);
    }
}
