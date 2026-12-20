package com.foundit.foundit.dto;

import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class AnnonceResponse {

    private Long id;
    private String titre;
    private String description;
    private String lieu;
    private LocalDate dateEvenement;
    private LocalDateTime datePublication;
    private TypeAnnonce type;
    private StatutAnnonce statut;
    private Categorie categorie;
    private String categorieLibelle;

    // infs de l'auteur 
    private Long utilisateurId;
    private String auteurNom;
    private String auteurPrenom;

    private List<ContactDto> contacts = new ArrayList<>();
    private List<PhotoDto> photos = new ArrayList<>();
}
