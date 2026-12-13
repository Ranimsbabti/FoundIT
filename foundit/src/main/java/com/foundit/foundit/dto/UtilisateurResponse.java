package com.foundit.foundit.dto;

import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;

public record UtilisateurResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        String faculte,
        String departement,
        RoleUtilisateur role
) {

    public static UtilisateurResponse from(Utilisateur u) {
        return new UtilisateurResponse(
                u.getId(), u.getNom(), u.getPrenom(), u.getEmail(),
                u.getFaculte(), u.getDepartement(), u.getRole());
    }
}