package com.foundit.foundit.service;

import com.foundit.foundit.dto.CorrespondanceResponse;
import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.entity.Correspondance;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import com.foundit.foundit.exception.AnnonceNotFoundException;
import com.foundit.foundit.mapper.CorrespondanceMapper;
import com.foundit.foundit.repository.AnnonceRepository;
import com.foundit.foundit.repository.CorrespondanceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CorrespondanceService {

    private final AnnonceRepository annonceRepository;
    private final CorrespondanceRepository correspondanceRepository;
    private final ScoreCalculator scoreCalculator;

    @Value("${foundit.matching.seuil}")
    private double seuil;

    public CorrespondanceService(AnnonceRepository annonceRepository,
                                 CorrespondanceRepository correspondanceRepository,
                                 ScoreCalculator scoreCalculator) {
        this.annonceRepository = annonceRepository;
        this.correspondanceRepository = correspondanceRepository;
        this.scoreCalculator = scoreCalculator;
    }



    //Lorsqu'une nouvelle annonce est publié, on ajoute ses correspondances
    @Transactional
    public List<Correspondance> ajouterCorrespondances(Annonce annonce) {
        List<Correspondance> resultat = new ArrayList<>();

        if(annonce.getStatut()== StatutAnnonce.RESOLU){
            return new ArrayList<>();
        }
        TypeAnnonce typeOppose;
        if (annonce.getType()==TypeAnnonce.PERDU){
            typeOppose= TypeAnnonce.TROUVE;
        } else{
            typeOppose= TypeAnnonce.PERDU;
        }

        List<Annonce> annonces=annonceRepository.findByTypeAndStatut(typeOppose,StatutAnnonce.ACTIVE);

        for (Annonce a: annonces){
            Annonce perdue;
            Annonce trouvee;
            if (annonce.getType() == TypeAnnonce.PERDU) {
                perdue = annonce;
                trouvee = a;
            } else {
                perdue = a;
                trouvee = annonce;
            }

            //Si Les deux annonces sont du même utilisateur
            if (perdue.getUtilisateur().getId().equals(trouvee.getUtilisateur().getId())) {
                continue;
            }
            //Si la correspondance existe déja
            if (correspondanceRepository.existsByAnnoncePerdueIdAndAnnonceTrouveeId(perdue.getId(), trouvee.getId())) {
                continue;
            }

            double score= scoreCalculator.calculer(perdue,trouvee);
            if (score >= seuil) {
                Correspondance correspondance= new Correspondance(perdue, trouvee, score);
                resultat.add(correspondanceRepository.save(correspondance));
            }
        }


        return resultat;
    }




    @Transactional(readOnly = true)
    public List<CorrespondanceResponse> consulterCorrespondances(Long id){
        if(!annonceRepository.existsById(id)) {
            throw new AnnonceNotFoundException(id);
        }
        List<Correspondance> correspondances=correspondanceRepository.findByAnnonceId(id);
        List<CorrespondanceResponse> correspondanceResponses= new ArrayList<>();
        for (Correspondance c:correspondances){
            CorrespondanceResponse reponse = CorrespondanceMapper.toResponse(c, id);
            // RG-07 : on ne propose pas une annonce deja resolue
            if (reponse.getAutreAnnonce().getStatut() == StatutAnnonce.RESOLU) {
                continue;
            }
            correspondanceResponses.add(reponse);
        }
        return correspondanceResponses;
    }

    @Transactional
    public void supprimerCorrespondances(Long annonceId){
        correspondanceRepository.deleteByAnnonceId(annonceId);
    }

}