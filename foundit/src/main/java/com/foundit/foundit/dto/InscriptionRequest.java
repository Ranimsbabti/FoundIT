package com.foundit.foundit.dto;

import com.foundit.foundit.enums.RoleUtilisateur;

public record InscriptionRequest(
        String nom,
        String prenom,
        String email,
        String motDePasse,
        String faculte,
        String departement,
        RoleUtilisateur role
) {}