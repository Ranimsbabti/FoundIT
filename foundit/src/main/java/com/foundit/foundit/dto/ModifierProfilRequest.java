package com.foundit.foundit.dto;

public record ModifierProfilRequest(
        String nom,
        String prenom,
        String faculte,
        String departement
) {}