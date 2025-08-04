package com.contrat.service;

import com.contrat.entity.Contrat;
import com.contrat.repository.ContratRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContratExpirationService implements CommandLineRunner {

    @Autowired
    private ContratRepository contratRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.directeur.email}")
    private String directeurEmail;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== DÉMARRAGE DE L'APPLICATION ===");
        System.out.println("Test d'envoi de mails d'expiration au démarrage...");
        checkExpiringContrats();
        System.out.println("=== FIN TEST DÉMARRAGE ===");
    }

    @Scheduled(cron = "0 * * * * ?") // Exécution toutes les minutes (pour test)
    public void checkExpiringContrats() {
        System.out.println("=== VÉRIFICATION AUTOMATIQUE DES CONTRATS EXPIRANTS ===");
        System.out.println("Heure d'exécution : " + java.time.LocalDateTime.now());
        LocalDate today = LocalDate.now();
        LocalDate tenDaysLater = today.plusDays(10);
        
        System.out.println("Date aujourd'hui : " + today);
        System.out.println("Date limite (10 jours) : " + tenDaysLater);

        List<Contrat> expiringContrats = contratRepository.findContratsExpirantEntre(today, tenDaysLater);
        System.out.println("Nombre de contrats expirants trouvés : " + expiringContrats.size());

        for (Contrat contrat : expiringContrats) {
            String fournisseurEmail = contrat.getFournisseur().getEmail();
            System.out.println("Contrat : " + contrat.getReference() + " - Email fournisseur : " + fournisseurEmail);
            
            if (fournisseurEmail != null && !fournisseurEmail.isEmpty()) {
                try {
                    emailService.sendContratExpirationNotification(
                        fournisseurEmail,
                        contrat.getReference(),
                        contrat.getFournisseur().getRaisonSociale()
                    );
                    System.out.println("Mail envoyé avec succès pour le contrat : " + contrat.getReference());
                } catch (Exception e) {
                    System.out.println("Erreur lors de l'envoi du mail pour le contrat " + contrat.getReference() + " : " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("Pas d'email fournisseur pour le contrat : " + contrat.getReference());
            }
        }
        System.out.println("=== FIN VÉRIFICATION ===");
    }
} 