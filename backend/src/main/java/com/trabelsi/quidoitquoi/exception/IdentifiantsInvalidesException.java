package com.trabelsi.quidoitquoi.exception;

public class IdentifiantsInvalidesException extends RuntimeException {

    public IdentifiantsInvalidesException() {
        super("L'adresse courriel ou le mot de passe est incorrect.");
    }
}
