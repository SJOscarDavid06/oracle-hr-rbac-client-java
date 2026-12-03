package model;

/** Entrada del usuario no válida; el mensaje se muestra tal cual en la interfaz. */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}
