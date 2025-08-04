package com.contrat.controller;

import com.contrat.service.ContratService;
import com.contrat.service.FournisseurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;

@Controller
public class MainController {

    @Autowired
    private ContratService contratService;

    @Autowired
    private FournisseurService fournisseurService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalContrats", contratService.getAllContrats().size());
        model.addAttribute("totalFournisseurs", fournisseurService.getAllFournisseurs().size());
        model.addAttribute("recentContrats", contratService.getAllContrats().stream().limit(5).toList());
        model.addAttribute("expiringSoonCount", contratService.getContratsExpirantDans10Jours().size());
        model.addAttribute("expiringSoonContrats", contratService.getContratsExpirantDans10Jours());

        // Statistiques pour le camembert
        long nbActifs = contratService.countActifs();
        long nbResilies = contratService.countResilies();
        long nbExpires = contratService.countExpirés();
        model.addAttribute("nbActifs", nbActifs);
        model.addAttribute("nbResilies", nbResilies);
        model.addAttribute("nbExpires", nbExpires);
        model.addAttribute("pieData", Arrays.asList(nbActifs, nbExpires, nbResilies));

        // Statistiques pour le bar chart (contrats par mois)
        int annee = LocalDate.now().getYear();
        int[] contratsParMois = contratService.countContratsParMois(annee);
        model.addAttribute("anneeCourante", annee);
        model.addAttribute("contratsParMois", contratsParMois);
        // Conversion manuelle int[] -> List<Integer>
        java.util.List<Integer> contratsParMoisList = new java.util.ArrayList<>();
        for (int v : contratsParMois) contratsParMoisList.add(v);
        model.addAttribute("contratsParMoisList", contratsParMoisList);

        // Statistiques pour le horizontal bar chart (contrats par fournisseur)
        java.util.Map<String, Long> contratsParFournisseur = contratService.countContratsParFournisseur();
        model.addAttribute("contratsParFournisseur", contratsParFournisseur);
        model.addAttribute("fournisseursList", new ArrayList<>(contratsParFournisseur.keySet()));
        model.addAttribute("nbContratsFournisseursList", new ArrayList<>(contratsParFournisseur.values()));

        return "dashboard";
    }
} 