package com.OpenExam.openExam.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception levée lorsque l'on tente de créer une épreuve qui existe déjà.
 * Cette exception est une RuntimeException, ce qui signifie qu'elle est
 * une exception non vérifiée et n'a pas besoin d'être déclarée dans la
 * signature des méthodes.
 *
 * L'annotation @ResponseStatus(HttpStatus.CONFLICT) est une aide pour
 * Spring : si cette exception est lancée et n'est pas gérée explicitement
 * par un @ExceptionHandler dans un contrôleur, Spring enverra
 * automatiquement une réponse HTTP avec le statut 409 Conflict.
 */
@ResponseStatus(HttpStatus.CONFLICT) // Définit le statut HTTP par défaut pour cette exception
public class EpreuveAlreadyExistsException extends RuntimeException {

    /**
     * Constructeur pour créer une instance de l'exception avec un message.
     * @param message Le message décrivant la cause de l'exception.
     */
    public EpreuveAlreadyExistsException(String message) {
        super(message);
    }

    /**
     * Constructeur pour créer une instance de l'exception avec un message et une cause.
     * Utile lorsque cette exception est lancée en réponse à une autre exception.
     * @param message Le message décrivant la cause de l'exception.
     * @param cause La cause sous-jacente de cette exception.
     */
    public EpreuveAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}