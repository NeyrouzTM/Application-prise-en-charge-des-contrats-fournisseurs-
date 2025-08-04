package com.contrat.service;

import com.contrat.entity.Contrat;
import com.contrat.entity.Notification;
import com.contrat.entity.Utilisateur;
import com.contrat.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public List<Notification> getNotificationsByUtilisateur(Utilisateur utilisateur) {
        return notificationRepository.findByUtilisateurOrderByDateCreationDesc(utilisateur);
    }

    public List<Notification> getNotificationsNonLues(Utilisateur utilisateur) {
        return notificationRepository.findByUtilisateurAndLuOrderByDateCreationDesc(utilisateur, false);
    }

    public long getNombreNotificationsNonLues(Utilisateur utilisateur) {
        return notificationRepository.countByUtilisateurAndLu(utilisateur, false);
    }

    public Notification createNotification(String titre, String message, String type, Utilisateur utilisateur, Contrat contrat) {
        Notification notification = new Notification();
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setType(type);
        notification.setUtilisateur(utilisateur);
        notification.setContrat(contrat);
        notification.setLu(false);
        
        return notificationRepository.save(notification);
    }

    public void marquerCommeLue(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        notification.setLu(true);
        notificationRepository.save(notification);
    }

    public void marquerToutesCommeLues(Utilisateur utilisateur) {
        List<Notification> notifications = getNotificationsNonLues(utilisateur);
        for (Notification notification : notifications) {
            notification.setLu(true);
        }
        notificationRepository.saveAll(notifications);
    }

    public void verifierContratsExpirants(List<Contrat> contratsExpirants) {
        for (Contrat contrat : contratsExpirants) {
            if (contrat.getUtilisateur() != null) {
                createNotification(
                    "Contrat expirant",
                    "Le contrat " + contrat.getReference() + " expire le " + contrat.getDateFin(),
                    "EXPIRATION",
                    contrat.getUtilisateur(),
                    contrat
                );
            }
        }
    }

    public void notifierNouveauContrat(Contrat contrat) {
        if (contrat.getUtilisateur() != null) {
            createNotification(
                "Nouveau contrat créé",
                "Le contrat " + contrat.getReference() + " a été créé avec succès",
                "NOUVEAU_CONTRAT",
                contrat.getUtilisateur(),
                contrat
            );
        }
    }
} 