package com.contrat.controller;

import com.contrat.entity.Fournisseur;
import com.contrat.service.FournisseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/fournisseurs")
public class FournisseurController {

    @Autowired
    private FournisseurService fournisseurService;

    @GetMapping
    public String listFournisseurs(Model model, 
                                  @RequestParam(required = false) String search) {
        
        List<Fournisseur> fournisseurs;
        
        if (search != null && !search.trim().isEmpty()) {
            fournisseurs = fournisseurService.searchFournisseurs(search);
        } else {
            fournisseurs = fournisseurService.getAllFournisseurs();
        }
        
        model.addAttribute("fournisseurs", fournisseurs);
        return "fournisseurs/list";
    }

    @GetMapping("/new")
    public String showFournisseurForm(Model model) {
        model.addAttribute("fournisseur", new Fournisseur());
        return "fournisseurs/form";
    }

    @PostMapping("/save")
    public String saveFournisseur(@ModelAttribute("fournisseur") Fournisseur fournisseur, 
                                  @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
                                  RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.createFournisseur(fournisseur, logoFile);
            redirectAttributes.addFlashAttribute("message", "Fournisseur créé avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fournisseurs";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Fournisseur fournisseur = fournisseurService.getFournisseurById(id);
        model.addAttribute("fournisseur", fournisseur);
        return "fournisseurs/form";
    }

    @PostMapping("/update/{id}")
    public String updateFournisseur(@PathVariable("id") Long id, 
                                    @ModelAttribute("fournisseur") Fournisseur fournisseur, 
                                    @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
                                    RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.updateFournisseur(id, fournisseur, logoFile);
            redirectAttributes.addFlashAttribute("message", "Fournisseur modifié avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fournisseurs";
    }

    @GetMapping("/{id}/delete")
    public String deleteFournisseur(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            fournisseurService.deleteFournisseur(id);
            redirectAttributes.addFlashAttribute("message", "Fournisseur supprimé avec succès");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/fournisseurs";
    }
}