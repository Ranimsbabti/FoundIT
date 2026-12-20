package com.foundit.foundit.mapper;

import com.foundit.foundit.dto.AnnonceRequest;
import com.foundit.foundit.dto.AnnonceResponse;
import com.foundit.foundit.dto.ContactDto;
import com.foundit.foundit.dto.PhotoDto;
import com.foundit.foundit.entity.Annonce;
import com.foundit.foundit.entity.Contact;
import com.foundit.foundit.entity.Photo;

// conversion entite-dto pour les annonces
public class AnnonceMapper {

    // remplit une annonce avec les champs du formulaire
    public static void remplirAnnonce(Annonce annonce, AnnonceRequest request) {
        annonce.setTitre(request.getTitre());
        annonce.setDescription(request.getDescription());
        annonce.setLieu(request.getLieu());
        annonce.setDateEvenement(request.getDateEvenement());
        annonce.setType(request.getType());
        annonce.setCategorie(request.getCategorie());

        // on vide les anciennes listes, orphanRemoval supprime les lignes en base
        annonce.getContacts().clear();
        annonce.getPhotos().clear();

        for (ContactDto c : request.getContacts()) {
            Contact contact = new Contact();
            contact.setType(c.getType());
            contact.setValeur(c.getValeur());
            annonce.addContact(contact);
        }

        if (request.getPhotos() != null) {
            for (PhotoDto p : request.getPhotos()) {
                Photo photo = new Photo();
                photo.setUrl(p.getUrl());
                annonce.addPhoto(photo);
            }
        }
    }

    public static AnnonceResponse toResponse(Annonce annonce) {
        AnnonceResponse response = new AnnonceResponse();
        response.setId(annonce.getId());
        response.setTitre(annonce.getTitre());
        response.setDescription(annonce.getDescription());
        response.setLieu(annonce.getLieu());
        response.setDateEvenement(annonce.getDateEvenement());
        response.setDatePublication(annonce.getDatePublication());
        response.setType(annonce.getType());
        response.setStatut(annonce.getStatut());
        response.setCategorie(annonce.getCategorie());
        if (annonce.getCategorie() != null) {
            response.setCategorieLibelle(annonce.getCategorie().getLibelle());
        }

        if (annonce.getUtilisateur() != null) {
            response.setUtilisateurId(annonce.getUtilisateur().getId());
            response.setAuteurNom(annonce.getUtilisateur().getNom());
            response.setAuteurPrenom(annonce.getUtilisateur().getPrenom());
        }

        for (Contact c : annonce.getContacts()) {
            response.getContacts().add(new ContactDto(c.getId(), c.getType(), c.getValeur()));
        }
        for (Photo p : annonce.getPhotos()) {
            response.getPhotos().add(new PhotoDto(p.getId(), p.getUrl()));
        }

        return response;
    }
}
