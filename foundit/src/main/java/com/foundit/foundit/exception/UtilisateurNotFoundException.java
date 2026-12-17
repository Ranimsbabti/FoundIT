package com.foundit.foundit.exception;

public class UtilisateurNotFoundException extends RuntimeException {

    public UtilisateurNotFoundException(Long id) {
        super("Utilisateur introuvable avec l'id : " + id);
    }
}
