package com.foundit.foundit.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CorrespondanceResponse {

        private Long id;
        private double score;
        private LocalDateTime dateCalcul;
        private AnnonceResponse autreAnnonce;

}
