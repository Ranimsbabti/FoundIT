package com.foundit.foundit.service;

import com.foundit.foundit.dto.AnnonceResponse;
import com.foundit.foundit.dto.UtilisateurResponse;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.exception.ActionNonAutoriseeException;
import com.foundit.foundit.exception.UtilisateurNotFoundException;
import com.foundit.foundit.repository.AnnonceRepository;
import com.foundit.foundit.repository.SignalementRepository;
import com.foundit.foundit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceRepository annonceRepository;
    private final SignalementRepository signalementRepository;
    private final AnnonceService annonceService;
    private final UtilisateurService utilisateurService;

    public List<UtilisateurResponse> consulterUtilisateurs() {
        return utilisateurRepository.findAll().stream().map(UtilisateurResponse::from).toList();
    }

    public UtilisateurResponse consulterUtilisateur(Long id) {
        return UtilisateurResponse.from(trouverUtilisateur(id));
    }

    public List<AnnonceResponse> consulterAnnonces() {
        return annonceService.getAll();
    }

    public AnnonceResponse consulterAnnonce(Long id) {
        return annonceService.getById(id);
    }

    // supprime aussi les signalements et les correspondances lies (voir AnnonceService)
    @Transactional
    public void supprimerAnnonce(Long id, String emailAdmin) {
        annonceService.supprimer(id, utilisateurService.trouverParEmail(emailAdmin));
    }

    // l'ordre est important a cause des cles etrangeres
    @Transactional
    public void supprimerUtilisateur(Long id, String emailAdmin) {
        Utilisateur utilisateur = trouverUtilisateur(id);
        if (utilisateur.getRole() == RoleUtilisateur.ADMIN) {
            throw new ActionNonAutoriseeException("Impossible de supprimer un compte administrateur");
        }

        Utilisateur admin = utilisateurService.trouverParEmail(emailAdmin);

        // 1. les signalements faits par cet utilisateur
        signalementRepository.deleteByUtilisateurId(id);
        // 2. ses annonces, avec leurs signalements, correspondances, contacts et photos
        annonceRepository.findByUtilisateurIdOrderByDatePublicationDesc(id)
                .forEach(annonce -> annonceService.supprimer(annonce.getId(), admin));
        // 3. l'utilisateur lui-meme
        utilisateurRepository.delete(utilisateur);
    }

    private Utilisateur trouverUtilisateur(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new UtilisateurNotFoundException(id));
    }
}
