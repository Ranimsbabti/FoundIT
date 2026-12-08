package com.foundit.foundit.enums;

import lombok.Getter;

@Getter
public enum Categorie {
    APPAREILS_ELECTRONIQUES("Appareils électroniques"),
    DOCUMENTS_ET_CARTES("Documents et cartes"),
    SACS_ET_ACCESSOIRES("Sacs et accessoires"),
    OBJETS_PERSONNELS("Objets personnels"),
    FOURNITURES_SCOLAIRES("Fournitures scolaires"),
    VETEMENT_ET_ACCESSOIRES("Vêtement et accessoires"),
    OBJETS_DIVERS("Objets divers"),
    MATERIELS_SPECIALISE("Matériels spécialisés");

    private final String libelle;

    Categorie(String libelle) {
        this.libelle = libelle;
    }
}
