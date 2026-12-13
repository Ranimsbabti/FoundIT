package com.foundit.foundit.dto;

import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.TypeAnnonce;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class AnnonceRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String titre;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "La description ne doit pas depasser 1000 caracteres")
    private String description;

    @NotBlank(message = "Le lieu est obligatoire")
    private String lieu;

    @NotNull(message = "La date de l'evenement est obligatoire")
    @PastOrPresent(message = "La date de l'evenement ne peut pas etre dans le futur")
    private LocalDate dateEvenement;

    @NotNull(message = "Le type (PERDU ou TROUVE) est obligatoire")
    private TypeAnnonce type;

    @NotNull(message = "La categorie est obligatoire")
    private Categorie categorie;

    @NotEmpty(message = "Il faut au moins un moyen de contact")
    @Valid
    private List<ContactDto> contacts = new ArrayList<>();

    // photos facultatives
    @Valid
    private List<PhotoDto> photos = new ArrayList<>();
}
