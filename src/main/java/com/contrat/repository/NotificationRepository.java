package com.contrat.repository;

import com.contrat.entity.Notification;
import com.contrat.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUtilisateurOrderByDateCreationDesc(Utilisateur utilisateur);
    
    List<Notification> findByUtilisateurAndLuOrderByDateCreationDesc(Utilisateur utilisateur, Boolean lu);
    
    long countByUtilisateurAndLu(Utilisateur utilisateur, Boolean lu);
} 