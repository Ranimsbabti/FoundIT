package com.foundit.foundit.mapper;

import com.foundit.foundit.dto.CorrespondanceResponse;
import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.entity.Correspondance;

public class CorrespondanceMapper {

    public static CorrespondanceResponse toResponse(Correspondance correspondance, Long annonceId){
        CorrespondanceResponse response= new CorrespondanceResponse();
        response.setId(correspondance.getId());
        response.setScore(correspondance.getScore());
        response.setDateCalcul(correspondance.getDateCalcul());
        Annonce autreAnnonce;
        if (correspondance.getAnnoncePerdue().getId().equals(annonceId)){
            // L'annonce consultée est la perdue, l'annonce demandée est la trouvée
            autreAnnonce= correspondance.getAnnonceTrouvee();

        } else {
            // L'annonce consulté est la trouvée, l'annonce demandée est la perdue
            autreAnnonce= correspondance.getAnnoncePerdue();
        }
        response.setAutreAnnonce(AnnonceMapper.toResponse(autreAnnonce));

        return response;
    }
}
