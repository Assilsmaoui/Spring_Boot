package com.iit.training.service;

import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class MockMailService {
    
    private List<Email> sentEmails = new ArrayList<>();
    
    public void sendEmail(String to, String subject, String body) {
        Email email = new Email(to, subject, body, LocalDateTime.now());
        sentEmails.add(email);
        
        System.out.println("=== EMAIL SENT ===");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body);
        System.out.println("Sent at: " + email.getSentAt());
        System.out.println("==================");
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
    
    public void notifyFormateurInscription(String formateurEmail, String formateurName, 
                                         String studentName, String courseTitle, boolean isInscription) {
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
    
    public List<Email> getSentEmails() {
        return new ArrayList<>(sentEmails);
    }
    
    public void clearEmails() {
        sentEmails.clear();
    }
    
    public static class Email {
        private String to;
        private String subject;
        private String body;
        private LocalDateTime sentAt;
        
        public Email(String to, String subject, String body, LocalDateTime sentAt) {
            this.to = to;
            this.subject = subject;
            this.body = body;
            this.sentAt = sentAt;
        }
        
        public String getTo() { return to; }
        public String getSubject() { return subject; }
        public String getBody() { return body; }
        public LocalDateTime getSentAt() { return sentAt; }
    }
}
