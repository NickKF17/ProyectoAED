package com.codurance.training.tasks.domain;

/** Objeto de valor: el texto que describe una tarea. */
public final class Description {
    private final String value;

    public Description(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Description)) {
            return false;
        }
        return value.equals(((Description) other).value);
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
