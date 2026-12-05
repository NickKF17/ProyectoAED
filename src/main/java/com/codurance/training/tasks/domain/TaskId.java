package com.codurance.training.tasks.domain;

/**
 * Objeto de valor: identifica una tarea. Solo admite letras y números (sin espacios
 * ni caracteres especiales). Dos TaskId con el mismo texto son iguales.
 */
public final class TaskId {
    private final String value;

    public TaskId(String value) {
        if (!value.matches("[A-Za-z0-9]+")) {
            throw new InvalidTaskIdException(value);
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof TaskId)) {
            return false;
        }
        return value.equals(((TaskId) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
