package com.contrat.service;

import com.contrat.entity.Utilisateur;
import com.contrat.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur getUtilisateurById(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        if (!utilisateurRepository.existsByNomUtilisateur(utilisateur.getNomUtilisateur())) {
            if (utilisateur.getEmail() != null && utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
                throw new RuntimeException("Email déjà existant");
            }

            // Encoder le mot de passe
            utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));

            // Définir le rôle par défaut si non spécifié
            if (utilisateur.getRole() == null) {
                utilisateur.setRole("ADMIN");
            }

            return utilisateurRepository.save(utilisateur);
        } else {
            throw new RuntimeException("Nom d'utilisateur déjà existant");
        }

    }

    public Utilisateur updateUtilisateur(Long id, Utilisateur utilisateur) {
        Utilisateur existingUtilisateur = getUtilisateurById(id);

        // Vérifier si le nom d'utilisateur est déjà pris par un autre utilisateur
        if (!existingUtilisateur.getNomUtilisateur().equals(utilisateur.getNomUtilisateur()) &&
            utilisateurRepository.existsByNomUtilisateur(utilisateur.getNomUtilisateur())) {
            throw new RuntimeException("Nom d'utilisateur déjà existant");
        }

        // Vérifier si l'email est déjà pris par un autre utilisateur
        if (utilisateur.getEmail() != null && !utilisateur.getEmail().equals(existingUtilisateur.getEmail()) &&
            utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new RuntimeException("Email déjà existant");
        }

        // Mettre à jour les champs
        existingUtilisateur.setNomUtilisateur(utilisateur.getNomUtilisateur());
        existingUtilisateur.setEmail(utilisateur.getEmail());
        existingUtilisateur.setNomComplet(utilisateur.getNomComplet());
        existingUtilisateur.setRole(utilisateur.getRole());
        existingUtilisateur.setActif(utilisateur.getActif());

        // Encoder le mot de passe seulement s'il a été modifié
        if (utilisateur.getMotDePasse() != null && !utilisateur.getMotDePasse().isEmpty()) {
            existingUtilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));
        }

        return utilisateurRepository.save(existingUtilisateur);
    }

    public void deleteUtilisateur(Long id) {
        utilisateurRepository.deleteById(id);
    }

    public Utilisateur findByNomUtilisateur(String nomUtilisateur) {
        return utilisateurRepository.findByNomUtilisateur(nomUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    public Utilisateur findByEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElse(null); // Retourne null si non trouvé au lieu de lever une exception
    }
} 