package com.foundit.foundit.exception;

public class SignalementNotFoundException extends RuntimeException {

    public SignalementNotFoundException(Long id) {
        super("Signalement introuvable avec l'id : " + id);
    }
}
