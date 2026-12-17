package com.foundit.foundit.service;

import com.foundit.foundit.dto.AnnonceRequest;
import com.foundit.foundit.dto.AnnonceResponse;
import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.Categorie;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.enums.StatutAnnonce;
import com.foundit.foundit.enums.TypeAnnonce;
import com.foundit.foundit.exception.ActionNonAutoriseeException;
import com.foundit.foundit.exception.AnnonceNotFoundException;
import com.foundit.foundit.mapper.AnnonceMapper;
import com.foundit.foundit.repository.AnnonceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// L'utilisateur connecte est passe en parametre 
// (partie utilisateur) qui le recupere et le donne au service.
@Service
@RequiredArgsConstructor
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final CorrespondanceService correspondanceService;
    private final com.foundit.foundit.repository.SignalementRepository signalementRepository;

    // ---------- publication / gestion ----------

    @Transactional
    public AnnonceResponse publier(AnnonceRequest request, Utilisateur auteur) {
        Annonce annonce = new Annonce();
        AnnonceMapper.remplirAnnonce(annonce, request);
        annonce.setUtilisateur(auteur);
        annonce.setStatut(StatutAnnonce.ACTIVE);

        Annonce saved = annonceRepository.save(annonce);

        correspondanceService.ajouterCorrespondances(saved);

        return AnnonceMapper.toResponse(saved);
    }

    @Transactional
    public AnnonceResponse modifier(Long id, AnnonceRequest request, Utilisateur utilisateur) {
        Annonce annonce = trouverAnnonce(id);
        verifierDroits(annonce, utilisateur);

        AnnonceMapper.remplirAnnonce(annonce, request);
        Annonce saved = annonceRepository.save(annonce);

        // l'annonce a change (type, lieu, date...) : on recalcule ses correspondances
        correspondanceService.supprimerCorrespondances(id);
        if (saved.getStatut() == StatutAnnonce.ACTIVE) {
            correspondanceService.ajouterCorrespondances(saved);
        }
        return AnnonceMapper.toResponse(saved);
    }

    @Transactional
    public void supprimer(Long id, Utilisateur utilisateur) {
        Annonce annonce = trouverAnnonce(id);
        verifierDroits(annonce, utilisateur);
        signalementRepository.deleteByAnnonceId(id);
        correspondanceService.supprimerCorrespondances(id);
        annonceRepository.delete(annonce);
    }

    @Transactional
    public AnnonceResponse changerStatut(Long id, StatutAnnonce statut, Utilisateur utilisateur) {
        Annonce annonce = trouverAnnonce(id);
        verifierDroits(annonce, utilisateur);

        annonce.setStatut(statut);
        Annonce saved = annonceRepository.save(annonce);

        // si l'annonce redevient ACTIVE, on recalcule ses correspondances
        // (si elle passe a RESOLU, elles sont masquees dans CorrespondanceService)
        if (statut == StatutAnnonce.ACTIVE) {
            correspondanceService.supprimerCorrespondances(id);
            correspondanceService.ajouterCorrespondances(saved);
        }
        return AnnonceMapper.toResponse(saved);
    }

    // ----------  consultation (accessible sans connexion)----------

    // filtres facultatifs et combinables (null = pas de filtre)
    @Transactional(readOnly = true)
    public List<AnnonceResponse> filtrer(TypeAnnonce type, StatutAnnonce statut,
                                         Categorie categorie, String motCle) {
        String q = (motCle == null || motCle.isBlank()) ? null : motCle.trim().toLowerCase();
        return annonceRepository.findAllByOrderByDatePublicationDesc().stream()
                .filter(a -> type == null || a.getType() == type)
                .filter(a -> statut == null || a.getStatut() == statut)
                .filter(a -> categorie == null || a.getCategorie() == categorie)
                .filter(a -> q == null
                        || a.getTitre().toLowerCase().contains(q)
                        || a.getDescription().toLowerCase().contains(q))
                .map(AnnonceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> getAll() {
        return toResponses(annonceRepository.findAllByOrderByDatePublicationDesc());
    }

    @Transactional(readOnly = true)
    public AnnonceResponse getById(Long id) {
        return AnnonceMapper.toResponse(trouverAnnonce(id));
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> getMesAnnonces(Long utilisateurId) {
        return toResponses(annonceRepository.findByUtilisateurIdOrderByDatePublicationDesc(utilisateurId));
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> getByType(TypeAnnonce type) {
        return toResponses(annonceRepository.findByTypeOrderByDatePublicationDesc(type));
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> getByStatut(StatutAnnonce statut) {
        return toResponses(annonceRepository.findByStatutOrderByDatePublicationDesc(statut));
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> getByCategorie(Categorie categorie) {
        return toResponses(annonceRepository.findByCategorieOrderByDatePublicationDesc(categorie));
    }

    @Transactional(readOnly = true)
    public List<AnnonceResponse> rechercher(String motCle) {
        return toResponses(annonceRepository.findByTitreContainingIgnoreCase(motCle));
    }

    // ---------- pour la partie correspondances ----------

    // renvoie les annonces du type oppose encore ACTIVE
    public List<Annonce> getAnnoncesCandidates(Annonce nouvelle) {
        TypeAnnonce typeOppose = (nouvelle.getType() == TypeAnnonce.PERDU)
                ? TypeAnnonce.TROUVE
                : TypeAnnonce.PERDU;
        return annonceRepository.findByTypeAndStatut(typeOppose, StatutAnnonce.ACTIVE);
    }

    // ---------- methodes utilitaires ----------

    public Annonce trouverAnnonce(Long id) {
        return annonceRepository.findById(id)
                .orElseThrow(() -> new AnnonceNotFoundException(id));
    }

    // seul l'auteur ou un admin peut modifier / supprimer 
    private void verifierDroits(Annonce annonce, Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new ActionNonAutoriseeException("Vous devez etre connecte");
        }
        boolean estAuteur = annonce.getUtilisateur().getId().equals(utilisateur.getId());
        boolean estAdmin = utilisateur.getRole() == RoleUtilisateur.ADMIN;

        if (!estAuteur && !estAdmin) {
            throw new ActionNonAutoriseeException("Vous n'etes pas l'auteur de cette annonce");
        }
    }

    private List<AnnonceResponse> toResponses(List<Annonce> annonces) {
        return annonces.stream()
                .map(AnnonceMapper::toResponse)
                .toList();
    }
}
