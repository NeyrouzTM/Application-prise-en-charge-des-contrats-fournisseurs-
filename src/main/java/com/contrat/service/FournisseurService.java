package com.contrat.service;

import com.contrat.entity.Fournisseur;
import com.contrat.repository.FournisseurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class FournisseurService {

    @Autowired
    private FournisseurRepository fournisseurRepository;

    public List<Fournisseur> getAllFournisseurs() {
        return fournisseurRepository.findAll();
    }

    public Fournisseur getFournisseurById(Long id) {
        return fournisseurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fournisseur non trouvé"));
    }

    public Fournisseur createFournisseur(Fournisseur fournisseur, MultipartFile logo) {
        if (fournisseurRepository.existsByMatriculeFiscale(fournisseur.getMatriculeFiscale())) {
            throw new RuntimeException("Matricule fiscale déjà existant");
        }

        if (logo != null && !logo.isEmpty()) {
            try {
                fournisseur.setLogo(logo.getBytes());
            } catch (IOException e) {
                throw new RuntimeException("Échec du traitement du logo", e);
            }
        }

        return fournisseurRepository.save(fournisseur);
    }

    public Fournisseur updateFournisseur(Long id, Fournisseur fournisseur, MultipartFile logo) {
        Fournisseur existingFournisseur = getFournisseurById(id);

        // Mettre à jour les champs
        existingFournisseur.setRaisonSociale(fournisseur.getRaisonSociale());
        existingFournisseur.setNumeroTelephone(fournisseur.getNumeroTelephone());
        existingFournisseur.setEmail(fournisseur.getEmail());
        existingFournisseur.setAdresse(fournisseur.getAdresse());
        existingFournisseur.setActif(fournisseur.getActif());

        if (logo != null && !logo.isEmpty()) {
            try {
                existingFournisseur.setLogo(logo.getBytes());
            } catch (IOException e) {
                throw new RuntimeException("Échec du traitement du logo", e);
            }
        }

        return fournisseurRepository.save(existingFournisseur);
    }

    public void deleteFournisseur(Long id) {
        fournisseurRepository.deleteById(id);
    }

    public List<Fournisseur> searchFournisseurs(String search) {
        return fournisseurRepository.searchFournisseurs(search);
    }

    public List<Fournisseur> getFournisseursActifs() {
        return fournisseurRepository.findByActif(true);
    }
} 