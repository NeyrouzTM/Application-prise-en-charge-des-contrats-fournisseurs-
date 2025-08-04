package com.contrat.controller;

import com.contrat.entity.Utilisateur;
import com.contrat.service.UtilisateurService;
import com.contrat.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Random;
import com.contrat.entity.Contrat;
import com.contrat.service.ContratService;
import java.time.LocalDate;
import java.util.List;
import com.contrat.entity.Fournisseur;
import com.contrat.service.FournisseurService;

@Controller
public class AuthController {

    @Autowired
    private UtilisateurService utilisateurService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ContratService contratService;

    @Autowired
    private FournisseurService fournisseurService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("utilisateur") Utilisateur utilisateur,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        System.out.println("Tentative d'inscription : " + utilisateur);
        if (result.hasErrors()) {
            System.out.println("Erreurs de validation : " + result.getAllErrors());
            return "register";
        }
        try {
            utilisateurService.createUtilisateur(utilisateur);
            redirectAttributes.addFlashAttribute("message", "Compte créé avec succès ! Vous pouvez maintenant vous connecter.");
            return "redirect:/login?registered=true";
        } catch (RuntimeException e) {
            System.out.println("Erreur lors de la création : " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@ModelAttribute("email") String email, RedirectAttributes redirectAttributes) {
        System.out.println("=== DÉBUT PROCESSUS MOT DE PASSE OUBLIÉ ===");
        System.out.println("Email saisi : " + email);
        try {
            Utilisateur utilisateur = utilisateurService.findByEmail(email);
            if (utilisateur == null) {
                System.out.println("Email non trouvé dans la base : " + email);
                redirectAttributes.addFlashAttribute("error", "Aucun compte associé à cette adresse email.");
                return "redirect:/login";
            }
            // Générer un code à 6 chiffres
            String code = String.format("%06d", new Random().nextInt(999999));
            utilisateur.setResetCode(code);
            utilisateur.setResetCodeExpiration(LocalDateTime.now().plusMinutes(15));
            utilisateurService.createUtilisateur(utilisateur); // save
            // Envoyer le code par email
            emailService.sendSimpleMessage(
                email,
                "Code de réinitialisation de votre mot de passe",
                "Bonjour " + utilisateur.getNomUtilisateur() + ",\n\n" +
                "Votre code de réinitialisation est : " + code + "\n" +
                "Ce code est valable 15 minutes.\n\n" +
                "Si ce n'est pas vous, ignorez ce message.\n\n" +
                "Cordialement,\nÉquipe de Gestion des Contrats"
            );
            System.out.println("Code envoyé avec succès à : " + email);
            redirectAttributes.addFlashAttribute("message", "Un code de réinitialisation a été envoyé à votre adresse.");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/reset-password";
        } catch (Exception e) {
            System.out.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Erreur lors de l'envoi de l'email. Contactez l'administrateur.");
        }
        System.out.println("=== FIN PROCESSUS MOT DE PASSE OUBLIÉ ===");
        return "redirect:/login";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm() {
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@ModelAttribute("email") String email,
                                       @ModelAttribute("code") String code,
                                       @ModelAttribute("newPassword") String newPassword,
                                       RedirectAttributes redirectAttributes) {
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur == null) {
            redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable.");
            return "redirect:/reset-password";
        }
        if (utilisateur.getResetCode() == null || utilisateur.getResetCodeExpiration() == null
            || !utilisateur.getResetCode().equals(code)
            || utilisateur.getResetCodeExpiration().isBefore(LocalDateTime.now())) {
            redirectAttributes.addFlashAttribute("error", "Code invalide ou expiré.");
            redirectAttributes.addFlashAttribute("email", email);
            return "redirect:/reset-password";
        }
        utilisateur.setMotDePasse(newPassword); // sera encodé dans le service
        utilisateur.setResetCode(null);
        utilisateur.setResetCodeExpiration(null);
        utilisateurService.createUtilisateur(utilisateur);
        redirectAttributes.addFlashAttribute("message", "Mot de passe réinitialisé avec succès. Vous pouvez vous connecter.");
        return "redirect:/login";
    }

    @GetMapping("/create-test-user")
    public String createTestUser() {
        try {
            Utilisateur testUser = new Utilisateur();
            testUser.setNomUtilisateur("testuser");
            testUser.setEmail("test@example.com");
            testUser.setMotDePasse("password123");
            testUser.setNomComplet("Utilisateur Test");
            testUser.setRole("ADMIN");
            testUser.setActif(true);
            
            utilisateurService.createUtilisateur(testUser);
            return "redirect:/login?message=Utilisateur de test créé avec email: test@example.com";
        } catch (Exception e) {
            return "redirect:/login?error=" + e.getMessage();
        }
    }

    @GetMapping("/test-mail")
    @ResponseBody
    public String testMail() {
        try {
            // Envoi du mail de test à l'adresse demandée
            emailService.sendSimpleMessage("neyrouztoumi02@gmail.com", "Test d'envoi", "Ceci est un test d'envoi d'email depuis l'application.");
            return "Mail envoyé avec succès !";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de l'envoi : " + e.getMessage();
        }
    }

    @GetMapping("/test-expiration-mails")
    @ResponseBody
    public String testExpirationMails() {
        try {
            // Déclencher manuellement l'envoi des mails d'expiration
            LocalDate today = LocalDate.now();
            LocalDate tenDaysLater = today.plusDays(10);
            
            List<Contrat> expiringContrats = contratService.getContratsExpirantEntre(today, tenDaysLater);
            
            int emailsSent = 0;
            for (Contrat contrat : expiringContrats) {
                String fournisseurEmail = contrat.getFournisseur().getEmail();
                if (fournisseurEmail != null && !fournisseurEmail.isEmpty()) {
                    emailService.sendContratExpirationNotification(
                        fournisseurEmail,
                        contrat.getReference(),
                        contrat.getFournisseur().getRaisonSociale()
                    );
                    emailsSent++;
                }
            }
            
            return "Mails d'expiration envoyés : " + emailsSent + " sur " + expiringContrats.size() + " contrats expirants";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de l'envoi des mails d'expiration : " + e.getMessage();
        }
    }

    @GetMapping("/test-forgot-password")
    @ResponseBody
    public String testForgotPassword() {
        try {
            // Test avec l'email de test
            String testEmail = "neyrouztoumi02@gmail.com";
            Utilisateur utilisateur = utilisateurService.findByEmail(testEmail);
            
            if (utilisateur == null) {
                // Créer un utilisateur de test
                System.out.println("Création d'un utilisateur de test avec l'email : " + testEmail);
                utilisateur = new Utilisateur();
                utilisateur.setNomUtilisateur("testuser");
                utilisateur.setEmail(testEmail);
                utilisateur.setMotDePasse("password123");
                utilisateur.setNomComplet("Utilisateur Test");
                utilisateur.setRole("ADMIN");
                utilisateur.setActif(true);
                
                utilisateur = utilisateurService.createUtilisateur(utilisateur);
                System.out.println("Utilisateur de test créé avec succès");
            }
            
            // Générer un code à 6 chiffres
            String code = String.format("%06d", new Random().nextInt(999999));
            utilisateur.setResetCode(code);
            utilisateur.setResetCodeExpiration(LocalDateTime.now().plusMinutes(15));
            utilisateurService.createUtilisateur(utilisateur);
            
            // Envoyer le code par email
            emailService.sendSimpleMessage(
                testEmail,
                "Code de réinitialisation de votre mot de passe",
                "Bonjour " + utilisateur.getNomUtilisateur() + ",\n\n" +
                "Votre code de réinitialisation est : " + code + "\n" +
                "Ce code est valable 15 minutes.\n\n" +
                "Si ce n'est pas vous, ignorez ce message.\n\n" +
                "Cordialement,\nÉquipe de Gestion des Contrats"
            );
            
            return "Mail de réinitialisation envoyé avec succès à : " + testEmail + " (Code : " + code + ")";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de l'envoi du mail de réinitialisation : " + e.getMessage();
        }
    }

    @GetMapping("/create-test-expiring-contract")
    @ResponseBody
    public String createTestExpiringContract() {
        try {
            // Créer un fournisseur de test avec email
            Fournisseur fournisseur = new Fournisseur();
            fournisseur.setRaisonSociale("Fournisseur Test Expiration");
            fournisseur.setMatriculeFiscale("MF123456789");
            fournisseur.setEmail("neyrouztoumi02@gmail.com"); // Email de test
            fournisseur.setNumeroTelephone("+216 71 123 456");
            fournisseur.setAdresse("Adresse de test");
            fournisseur.setActif(true);
            
            // Sauvegarder le fournisseur
            Fournisseur savedFournisseur = fournisseurService.createFournisseur(fournisseur, null);
            
            // Créer un contrat qui expire dans 5 jours
            Contrat contrat = new Contrat();
            contrat.setReference("TEST-EXP-" + System.currentTimeMillis());
            contrat.setObjet("Contrat de test pour expiration");
            contrat.setType("SERVICES");
            contrat.setCategorie("Test");
            contrat.setStructureBeneficiaire("Test");
            contrat.setMontant(new java.math.BigDecimal("1000.00"));
            contrat.setTypePaiement("MENSUEL");
            contrat.setStatut("ACTIF");
            contrat.setRenouvelable(false);
            contrat.setDateSignature(LocalDate.now());
            contrat.setDateDebut(LocalDate.now());
            contrat.setDateFin(LocalDate.now().plusDays(5)); // Expire dans 5 jours
            
            // Sauvegarder le contrat
            Contrat savedContrat = contratService.createContrat(contrat, savedFournisseur.getId(), null);
            
            return "Contrat de test créé avec succès !\n" +
                   "Référence : " + savedContrat.getReference() + "\n" +
                   "Date d'expiration : " + savedContrat.getDateFin() + "\n" +
                   "Email fournisseur : " + savedFournisseur.getEmail() + "\n" +
                   "Le mail d'expiration sera envoyé automatiquement dans les prochaines minutes.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur lors de la création du contrat de test : " + e.getMessage();
        }
    }
} 