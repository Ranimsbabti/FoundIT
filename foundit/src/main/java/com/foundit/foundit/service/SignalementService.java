package com.foundit.foundit.service;

import com.foundit.foundit.dto.SignalementRequest;
import com.foundit.foundit.dto.SignalementResponse;
import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.entity.Signalement;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.StatutSignalement;
import com.foundit.foundit.exception.AnnonceNotFoundException;
import com.foundit.foundit.exception.SignalementNotFoundException;
import com.foundit.foundit.mapper.SignalementMapper;
import com.foundit.foundit.repository.AnnonceRepository;
import com.foundit.foundit.repository.SignalementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SignalementService {

    private final SignalementRepository signalementRepository;
    private final AnnonceRepository annonceRepository;

    @Transactional
    public SignalementResponse signaler(Long annonceId, SignalementRequest request, Utilisateur auteur) {
        Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(() -> new AnnonceNotFoundException(annonceId));

        if (annonce.getUtilisateur().getId().equals(auteur.getId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas signaler votre propre annonce");
        }
        if (signalementRepository.existsByAnnonceIdAndUtilisateurIdAndStatut(
                annonceId, auteur.getId(), StatutSignalement.EN_ATTENTE)) {
            throw new IllegalArgumentException("Vous avez deja un signalement en attente pour cette annonce");
        }

        Signalement signalement = new Signalement();
        signalement.setMotif(request.getMotif());
        signalement.setDescription(request.getDescription());
        signalement.setAnnonce(annonce);
        signalement.setUtilisateur(auteur);

        return SignalementMapper.toResponse(signalementRepository.save(signalement));
    }

    // statut == null : tous les signalements
    @Transactional(readOnly = true)
    public List<SignalementResponse> consulter(StatutSignalement statut) {
        List<Signalement> signalements = (statut == null)
                ? signalementRepository.findAllByOrderByDateSignalementDesc()
                : signalementRepository.findByStatutOrderByDateSignalementDesc(statut);
        return signalements.stream().map(SignalementMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SignalementResponse getById(Long id) {
        return SignalementMapper.toResponse(trouver(id));
    }

    @Transactional
    public SignalementResponse traiterSignalement(Long id) {
        Signalement signalement = trouver(id);
        if (signalement.getStatut() == StatutSignalement.TRAITE) {
            throw new IllegalArgumentException("Ce signalement est deja traite");
        }
        signalement.setStatut(StatutSignalement.TRAITE);
        return SignalementMapper.toResponse(signalementRepository.save(signalement));
    }

    private Signalement trouver(Long id) {
        return signalementRepository.findById(id)
                .orElseThrow(() -> new SignalementNotFoundException(id));
    }
}
