package com.foundit.foundit.mapper;

import com.foundit.foundit.dto.SignalementResponse;
import com.foundit.foundit.entity.Signalement;

public class SignalementMapper {

    public static SignalementResponse toResponse(Signalement s) {
        return new SignalementResponse(
                s.getId(), s.getMotif(), s.getDescription(),
                s.getDateSignalement(), s.getStatut(),
                s.getAnnonce().getId(), s.getAnnonce().getTitre(),
                s.getUtilisateur().getId(), s.getUtilisateur().getEmail());
    }
}
