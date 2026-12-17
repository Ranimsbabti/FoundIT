package com.foundit.foundit.dto;

import com.foundit.foundit.enums.StatutSignalement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class SignalementResponse {

    private Long id;
    private String motif;
    private String description;
    private LocalDateTime dateSignalement;
    private StatutSignalement statut;

    private Long annonceId;
    private String annonceTitre;

    private Long utilisateurId;
    private String utilisateurEmail;
}
