package com.foundit.foundit.service;

import com.foundit.foundit.entity.Utilisateur;
import com.foundit.foundit.enums.RoleUtilisateur;
import com.foundit.foundit.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public Utilisateur inscrire(Utilisateur utilisateur) {

        //ken l email deja msta3ml armi exception
        if (utilisateurRepository.existsByEmail(utilisateur.getEmail())) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }

        //ken ma 7atch mdp armi exception
        if (utilisateur.getMotDePasse() == null || utilisateur.getMotDePasse().isBlank()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire");
        }

        if (utilisateur.getRole() != RoleUtilisateur.ADMIN) {
            //ken ma 7atch nom , prenom wl fac mte3ou armi exception
            if (estVide(utilisateur.getNom()) || estVide(utilisateur.getPrenom()) || estVide(utilisateur.getFaculte())) {
                throw new IllegalArgumentException("Nom, prénom et faculté sont obligatoires");
            }
        }

        utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse())); //hashage  mta3 l mdp ba3d save

        return utilisateurRepository.save(utilisateur);
    }

    private boolean estVide(String texte) {
        return texte == null || texte.isBlank();
    }


    public Utilisateur modifierProfil(Long id,String nom,String prenom,String faculte,String departement) {

        Utilisateur utilisateur = utilisateurRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable"));
        if (utilisateur.getRole() != RoleUtilisateur.ADMIN) {
            if (estVide(nom) || estVide(prenom) || estVide(faculte)) {
                throw new IllegalArgumentException("Nom, prénom et faculté sont obligatoires");
            }
        }
        utilisateur.setNom(nom);
        utilisateur.setPrenom(prenom);
        utilisateur.setFaculte(faculte);
        utilisateur.setDepartement(departement);
        return utilisateurRepository.save(utilisateur);
    }

    public Utilisateur trouverParEmail(String email) {
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(()->new IllegalArgumentException("Utilisateur introuvable"));
    }
}