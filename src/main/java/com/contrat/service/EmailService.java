package com.contrat.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender emailSender;
    
    public void sendContratExpirationNotification(String to, String contratReference, String fournisseurName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Notification d'expiration de contrat");
        message.setText(String.format(
            "Cher Fournisseur,\n\n" +
            "Votre contrat arrive à expiration dans 10 jours :\n\n" +
            "Référence du contrat : %s\n" +
            "Nom du fournisseur : %s\n\n" +
            "Merci de prendre les dispositions nécessaires.\n\n" +
            "Cordialement,\n" +
            "Système de Gestion des Contrats",
            contratReference,
            fournisseurName
        ));
        
        emailSender.send(message);
    }

    public void sendSimpleMessage(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("contratcni@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        emailSender.send(message);
    }
    
    public void sendSimpleMessage(String to, String subject, String text, String from) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        emailSender.send(message);
    }
} 