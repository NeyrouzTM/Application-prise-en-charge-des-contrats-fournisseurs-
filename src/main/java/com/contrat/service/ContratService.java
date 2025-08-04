package com.contrat.service;

import com.contrat.entity.Contrat;
import com.contrat.entity.Fournisseur;
import com.contrat.entity.Utilisateur;
import com.contrat.repository.ContratRepository;
import com.contrat.repository.FournisseurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContratService {

    @Autowired
    private ContratRepository contratRepository;

    @Autowired
    private FournisseurRepository fournisseurRepository;

    @Autowired
    private NotificationService notificationService;

    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }

    public Contrat getContratById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contrat non trouvé"));
    }

    public Contrat createContrat(Contrat contrat, Long fournisseurId, Utilisateur utilisateur) {
        if (contratRepository.existsByReference(contrat.getReference())) {
            throw new RuntimeException("Référence de contrat déjà existante");
        }

        Fournisseur fournisseur = fournisseurRepository.findById(fournisseurId)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));

        contrat.setFournisseur(fournisseur);
        contrat.setUtilisateur(utilisateur);

        Contrat savedContrat = contratRepository.save(contrat);
        
        // Créer une notification pour le nouveau contrat
        notificationService.notifierNouveauContrat(savedContrat);
        
        return savedContrat;
    }

    public Contrat updateContrat(Long id, Contrat contrat, Long fournisseurId) {
        Contrat existingContrat = getContratById(id);

        // Vérifier si la référence est déjà prise par un autre contrat
        if (!existingContrat.getReference().equals(contrat.getReference()) &&
            contratRepository.existsByReference(contrat.getReference())) {
            throw new RuntimeException("Référence de contrat déjà existante");
        }

        Fournisseur fournisseur = fournisseurRepository.findById(fournisseurId)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));

        // Mettre à jour les champs
        existingContrat.setReference(contrat.getReference());
        existingContrat.setObjet(contrat.getObjet());
        existingContrat.setType(contrat.getType());
        existingContrat.setCategorie(contrat.getCategorie());
        existingContrat.setStructureBeneficiaire(contrat.getStructureBeneficiaire());
        existingContrat.setMontant(contrat.getMontant());
        existingContrat.setTypePaiement(contrat.getTypePaiement());
        existingContrat.setStatut(contrat.getStatut());
        existingContrat.setRenouvelable(contrat.getRenouvelable());
        existingContrat.setDateSignature(contrat.getDateSignature());
        existingContrat.setDateDebut(contrat.getDateDebut());
        existingContrat.setDateFin(contrat.getDateFin());
        existingContrat.setFournisseur(fournisseur);

        return contratRepository.save(existingContrat);
    }

    public void deleteContrat(Long id) {
        contratRepository.deleteById(id);
    }

    public List<Contrat> getContratsByFournisseur(Long fournisseurId) {
        Fournisseur fournisseur = fournisseurRepository.findById(fournisseurId)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
        return contratRepository.findByFournisseur(fournisseur);
    }

    public List<Contrat> getContratsByStatut(String statut) {
        return contratRepository.findByStatut(statut);
    }

    public List<Contrat> getContratsByType(String type) {
        return contratRepository.findByType(type);
    }

    public List<Contrat> searchContrats(String search) {
        return contratRepository.searchContrats(search);
    }

    public List<Contrat> getContratsExpirantEntre(LocalDate startDate, LocalDate endDate) {
        return contratRepository.findContratsExpirantEntre(startDate, endDate);
    }

    public List<Contrat> getContratsExpirantAvant(LocalDate date) {
        return contratRepository.findContratsExpirantAvant(date);
    }

    public List<Contrat> getContratsExpirantDans10Jours() {
        LocalDate today = LocalDate.now();
        LocalDate dateLimite = today.plusDays(10);
        return contratRepository.findContratsExpirantEntre(today, dateLimite);
    }

    // Ajoute une méthode pour notifier les contrats expirants
    public void notifierContratsExpirants() {
        LocalDate dateLimite = LocalDate.now().plusDays(10);
        List<Contrat> contratsExpirants = getContratsExpirantAvant(dateLimite);
        notificationService.verifierContratsExpirants(contratsExpirants);
    }

    // Statistiques pour le dashboard
    public long countByStatut(String statut) {
        return contratRepository.findByStatut(statut).size();
    }

    public long countExpirés() {
        // Un contrat est expiré si sa date de fin < aujourd'hui
        LocalDate today = LocalDate.now();
        return contratRepository.findAll().stream()
                .filter(c -> c.getDateFin() != null && c.getDateFin().isBefore(today))
                .count();
    }

    public long countActifs() {
        return countByStatut("ACTIF");
    }

    public long countResilies() {
        return countByStatut("RESILIE");
    }

    public int[] countContratsParMois(int annee) {
        int[] counts = new int[12];
        List<Contrat> contrats = contratRepository.findAll();
        for (Contrat c : contrats) {
            if (c.getDateSignature() != null && c.getDateSignature().getYear() == annee) {
                int mois = c.getDateSignature().getMonthValue();
                counts[mois - 1]++;
            }
        }
        return counts;
    }

    public java.util.Map<String, Long> countContratsParFournisseur() {
        java.util.Map<String, Long> map = new java.util.HashMap<>();
        List<Contrat> contrats = contratRepository.findAll();
        for (Contrat c : contrats) {
            String nom = c.getFournisseur() != null ? c.getFournisseur().getRaisonSociale() : "Inconnu";
            map.put(nom, map.getOrDefault(nom, 0L) + 1);
        }
        return map;
    }
} 