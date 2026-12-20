package com.foundit.foundit.controller;

import com.foundit.foundit.dto.AnnonceResponse;
import com.foundit.foundit.dto.SignalementResponse;
import com.foundit.foundit.dto.StatistiquesResponse;
import com.foundit.foundit.dto.UtilisateurResponse;
import com.foundit.foundit.enums.StatutSignalement;
import com.foundit.foundit.service.AdminService;
import com.foundit.foundit.service.AnnonceService;
import com.foundit.foundit.service.SignalementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// toutes les routes /admin/** sont reservees au role ADMIN (voir SecurityConfig)
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final SignalementService signalementService;
    private final AnnonceService annonceService;

    // ---------- utilisateurs ----------

    @GetMapping("/utilisateurs")
    public List<UtilisateurResponse> consulterUtilisateurs() {
        return adminService.consulterUtilisateurs();
    }

    @GetMapping("/utilisateurs/{id}")
    public UtilisateurResponse consulterUtilisateur(@PathVariable("id") Long id) {
        return adminService.consulterUtilisateur(id);
    }

    @DeleteMapping("/utilisateurs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerUtilisateur(@PathVariable("id") Long id, Authentication authentication) {
        adminService.supprimerUtilisateur(id, authentication.getName());
    }

    // ---------- annonces ----------

    @GetMapping("/annonces")
    public List<AnnonceResponse> consulterAnnonces() {
        return adminService.consulterAnnonces();
    }

    @GetMapping("/annonces/{id}")
    public AnnonceResponse consulterAnnonce(@PathVariable("id") Long id) {
        return adminService.consulterAnnonce(id);
    }

    @DeleteMapping("/annonces/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerAnnonce(@PathVariable("id") Long id, Authentication authentication) {
        adminService.supprimerAnnonce(id, authentication.getName());
    }

    // ---------- statistiques ----------

    @GetMapping("/statistiques")
    public StatistiquesResponse statistiques() {
        return annonceService.statistiques();
    }

    // ---------- signalements ----------

    @GetMapping("/signalements")
    public List<SignalementResponse> consulterSignalements(
            @RequestParam(name = "statut", required = false) StatutSignalement statut) {
        return signalementService.consulter(statut);
    }

    @GetMapping("/signalements/{id}")
    public SignalementResponse consulterSignalement(@PathVariable("id") Long id) {
        return signalementService.getById(id);
    }

    @PatchMapping("/signalements/{id}/traiter")
    public SignalementResponse traiterSignalement(@PathVariable("id") Long id) {
        return signalementService.traiterSignalement(id);
    }
}
