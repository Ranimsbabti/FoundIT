package com.foundit.foundit.controller;

import com.foundit.foundit.dto.InscriptionRequest;
import com.foundit.foundit.dto.UtilisateurResponse;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.service.UtilisateurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UtilisateurService utilisateurService;

    @PostMapping("/register")
    public ResponseEntity<UtilisateurResponse> register(@Valid @RequestBody InscriptionRequest request) {

        if (request.role()==null || request.role()==RoleUtilisateur.ADMIN || request.role()==RoleUtilisateur.VISITEUR) {
            throw new IllegalArgumentException("Rôle invalide");
        }

        Utilisateur utilisateur=new Utilisateur();
        utilisateur.setNom(request.nom());
        utilisateur.setPrenom(request.prenom());
        utilisateur.setEmail(request.email());
        utilisateur.setMotDePasse(request.motDePasse());
        utilisateur.setFaculte(request.faculte());
        utilisateur.setDepartement(request.departement());
        utilisateur.setRole(request.role());

        Utilisateur saved = utilisateurService.inscrire(utilisateur);

        UtilisateurResponse response=new UtilisateurResponse(
                saved.getId(),saved.getNom(),saved.getPrenom(),saved.getEmail(),saved.getFaculte(),saved.getDepartement(),
                saved.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}