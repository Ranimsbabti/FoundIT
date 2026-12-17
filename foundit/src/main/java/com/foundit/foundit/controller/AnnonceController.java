package com.foundit.foundit.controller;

import com.foundit.foundit.dto.AnnonceRequest;
import com.foundit.foundit.dto.AnnonceResponse;
import com.foundit.foundit.dto.StatutRequest;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import com.foundit.foundit.service.AnnonceService;
import com.foundit.foundit.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// GET /api/annonces et GET /api/annonces/{id} sont publics (voir SecurityConfig), le reste exige une connexion
@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
public class AnnonceController {

    private final AnnonceService annonceService;
    private final UtilisateurService utilisateurService;

    // ---------- consultation ----------

    // tous les filtres sont facultatifs et combinables : ?type=PERDU&statut=ACTIVE&categorie=...&q=portefeuille
    @GetMapping
    public List<AnnonceResponse> lister(
            @RequestParam(name = "type", required = false) TypeAnnonce type,
            @RequestParam(name = "statut", required = false) StatutAnnonce statut,
            @RequestParam(name = "categorie", required = false) Categorie categorie,
            @RequestParam(name = "q", required = false) String motCle) {
        return annonceService.filtrer(type, statut, categorie, motCle);
    }

    @GetMapping("/{id}")
    public AnnonceResponse getById(@PathVariable("id") Long id) {
        return annonceService.getById(id);
    }

    @GetMapping("/mes-annonces")
    public List<AnnonceResponse> mesAnnonces(Authentication authentication) {
        return annonceService.getMesAnnonces(utilisateurCourant(authentication).getId());
    }

    // ---------- gestion (utilisateur connecte) ----------

    @PostMapping
    public ResponseEntity<AnnonceResponse> publier(@Valid @RequestBody AnnonceRequest request,
                                                   Authentication authentication) {
        AnnonceResponse response = annonceService.publier(request, utilisateurCourant(authentication));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public AnnonceResponse modifier(@PathVariable("id") Long id,
                                    @Valid @RequestBody AnnonceRequest request,
                                    Authentication authentication) {
        return annonceService.modifier(id, request, utilisateurCourant(authentication));
    }

    @PatchMapping("/{id}/statut")
    public AnnonceResponse changerStatut(@PathVariable("id") Long id,
                                         @Valid @RequestBody StatutRequest request,
                                         Authentication authentication) {
        return annonceService.changerStatut(id, request.statut(), utilisateurCourant(authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable("id") Long id, Authentication authentication) {
        annonceService.supprimer(id, utilisateurCourant(authentication));
    }

    private Utilisateur utilisateurCourant(Authentication authentication) {
        return utilisateurService.trouverParEmail(authentication.getName());
    }
}
