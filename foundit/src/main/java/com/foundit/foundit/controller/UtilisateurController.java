package com.foundit.foundit.controller;

import com.foundit.foundit.dto.ModifierProfilRequest;
import com.foundit.foundit.dto.UtilisateurResponse;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.service.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utilisateurs")
@RequiredArgsConstructor
public class UtilisateurController {

    private final UtilisateurService utilisateurService;

    @GetMapping("/me")
    public UtilisateurResponse monProfil(Authentication authentication) {
        Utilisateur utilisateur = utilisateurService.trouverParEmail(authentication.getName());
        return UtilisateurResponse.from(utilisateur);
    }

    @PutMapping("/me")
    public UtilisateurResponse modifierMonProfil(Authentication authentication,
                                                 @RequestBody ModifierProfilRequest request) {
        Utilisateur utilisateur = utilisateurService.trouverParEmail(authentication.getName());
        Utilisateur modifie = utilisateurService.modifierProfil(
                utilisateur.getId(),
                request.nom(), request.prenom(),
                request.faculte(), request.departement());
        return UtilisateurResponse.from(modifie);
    }
}