package com.trabelsi.quidoitquoi.exception;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GestionnaireErreursGlobal {

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<ErreurReponse> traiterIdentifiantsInvalides(
            IdentifiantsInvalidesException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.UNAUTHORIZED, exception.getMessage(), requete);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErreurReponse> traiterAccesRefuse(
            AccessDeniedException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.FORBIDDEN, exception.getMessage(), requete);
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    public ResponseEntity<ErreurReponse> traiterIntrouvable(
            RessourceIntrouvableException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.NOT_FOUND, exception.getMessage(), requete);
    }

    @ExceptionHandler(RequeteInvalideException.class)
    public ResponseEntity<ErreurReponse> traiterRequeteInvalide(
            RequeteInvalideException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.BAD_REQUEST, exception.getMessage(), requete);
    }

    @ExceptionHandler(ServiceCourrielIndisponibleException.class)
    public ResponseEntity<ErreurReponse> traiterServiceCourrielIndisponible(
            ServiceCourrielIndisponibleException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.SERVICE_UNAVAILABLE, exception.getMessage(), requete);
    }

    @ExceptionHandler(ConflitMetierException.class)
    public ResponseEntity<ErreurReponse> traiterConflit(
            ConflitMetierException exception, HttpServletRequest requete) {
        return construireReponse(HttpStatus.CONFLICT, exception.getMessage(), requete);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> traiterValidation(
            MethodArgumentNotValidException exception, HttpServletRequest requete) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(erreur -> erreur.getDefaultMessage())
                .distinct()
                .collect(Collectors.joining(" "));
        return construireReponse(HttpStatus.BAD_REQUEST, message, requete);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<ErreurReponse> traiterRequeteMalFormee(
            Exception exception, HttpServletRequest requete) {
        return construireReponse(
                HttpStatus.BAD_REQUEST, "La requête contient des données invalides.", requete);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErreurReponse> traiterIntegrite(
            DataIntegrityViolationException exception, HttpServletRequest requete) {
        return construireReponse(
                HttpStatus.CONFLICT, "L'opération est incompatible avec les données existantes.", requete);
    }

    private ResponseEntity<ErreurReponse> construireReponse(
            HttpStatus statut, String message, HttpServletRequest requete) {
        ErreurReponse corps = new ErreurReponse(
                OffsetDateTime.now(), statut.value(), message, requete.getRequestURI());
        return ResponseEntity.status(statut).body(corps);
    }
}
