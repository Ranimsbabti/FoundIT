package com.foundit.foundit.exception;

// au cas ou un utilisateur essaye de modifier ou supprimer une annonce qui ne lui appartient pas
public class ActionNonAutoriseeException extends RuntimeException {

    public ActionNonAutoriseeException(String message) {
        super(message);
    }
}
