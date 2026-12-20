package com.foundit.foundit.exception;

public class AnnonceNotFoundException extends RuntimeException {

    public AnnonceNotFoundException(Long id) {
        super("Annonce introuvable avec l'id : " + id);
    }
}
