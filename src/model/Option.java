package model;

/**
 * Elemento de una lista desplegable: valor que se envía a la base y texto visible.
 * Un id nulo representa "sin asignar" o "todos".
 */
public record Option<T>(T id, String label) {

    @Override
    public String toString() {
        return label;
    }
}
