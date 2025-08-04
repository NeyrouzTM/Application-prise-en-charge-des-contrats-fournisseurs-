package com.contrat.controller;

import com.contrat.entity.Contrat;
import com.contrat.entity.Utilisateur;
import com.contrat.service.ContratService;
import com.contrat.service.FournisseurService;
import com.contrat.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/contrats")
public class ContratController {

    @Autowired
    private ContratService contratService;

    @Autowired
    private FournisseurService fournisseurService;

    @Autowired
    private UtilisateurService utilisateurService;

    @GetMapping
    public String listContrats(Model model, 
                              @RequestParam(required = false) String search,
                              @RequestParam(required = false) String statut,
                              @RequestParam(required = false) String type) {
        
        List<Contrat> contrats;
        
        if (search != null && !search.trim().isEmpty()) {
            contrats = contratService.searchContrats(search);
        } else if (statut != null && !statut.trim().isEmpty()) {
            contrats = contratService.getContratsByStatut(statut);
        } else if (type != null && !type.trim().isEmpty()) {
            contrats = contratService.getContratsByType(type);
        } else {
            contrats = contratService.getAllContrats();
        }
        
        model.addAttribute("contrats", contrats);
        model.addAttribute("fournisseurs", fournisseurService.getAllFournisseurs());
        return "contrats/list";
    }

    @GetMapping("/new")
    public String showContratForm(Model model) {
        model.addAttribute("contrat", new Contrat());
        model.addAttribute("fournisseurs", fournisseurService.getAllFournisseurs());
        return "contrats/form";
    }

    @PostMapping
    public String saveContrat(@ModelAttribute("contrat") Contrat contrat,
                             @RequestParam("fournisseurId") Long fournisseurId,
                             RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Utilisateur utilisateur = utilisateurService.findByNomUtilisateur(auth.getName());
            
            contratService.createContrat(contrat, fournisseurId, utilisateur);
            redirectAttributes.addFlashAttribute("message", "Contrat créé avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contrats";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Contrat contrat = contratService.getContratById(id);
        model.addAttribute("contrat", contrat);
        model.addAttribute("fournisseurs", fournisseurService.getAllFournisseurs());
        return "contrats/form";
    }

    @PostMapping("/{id}")
    public String updateContrat(@PathVariable("id") Long id,
                               @ModelAttribute("contrat") Contrat contrat,
                               @RequestParam("fournisseurId") Long fournisseurId,
                               RedirectAttributes redirectAttributes) {
        try {
            contratService.updateContrat(id, contrat, fournisseurId);
            redirectAttributes.addFlashAttribute("message", "Contrat modifié avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contrats";
    }

    @GetMapping("/{id}/delete")
    public String deleteContrat(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            contratService.deleteContrat(id);
            redirectAttributes.addFlashAttribute("message", "Contrat supprimé avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contrats";
    }
} 