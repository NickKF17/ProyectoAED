package com.codurance.training.tasks.domain;

/** Objeto de valor: identifica una tarea. Dos TaskId con el mismo texto son iguales. */
public final class TaskId {
    private final String value;

    public TaskId(String value) {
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
