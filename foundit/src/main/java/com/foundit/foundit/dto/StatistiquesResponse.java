package com.foundit.foundit.dto;

import java.util.Map;

// GET /admin/statistiques
public record StatistiquesResponse(
        long totalAnnonces,
        Map<String, Long> parType,        // PERDU / TROUVE
        Map<String, Long> parStatut,      // ACTIVE / RESOLU
        Map<String, Long> parCategorie,   // libelle de la categorie -> nombre
        double tauxResolution             // en %
) {}
