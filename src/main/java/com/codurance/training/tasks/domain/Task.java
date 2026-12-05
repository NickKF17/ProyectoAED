package com.codurance.training.tasks.domain;

import java.util.Optional;

/** Entidad: una tarea. Su estado es privado y solo se cambia con sus métodos. */
public final class Task {
    private enum Status { PENDING, DONE }

    private final TaskId id;
    private final Description description;
    private Status status = Status.PENDING;

    public Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
    }

    // ---- Comandos (cambian la tarea y no devuelven nada) ----

    public void check() {
        status = Status.DONE;
    }

    public void uncheck() {
        status = Status.PENDING;
    }

    // ---- Consultas (no cambian nada) ----

    /** Devuelve esta misma tarea si tiene ese id; si no, devuelve vacío. */
    public Optional<Task> withId(TaskId searchedId) {
        if (id.equals(searchedId)) {
            return Optional.of(this);
        }
        return Optional.empty();
    }

    public TaskRecord toRecord() {
        return new TaskRecord(id.toString(), description.toString(), status == Status.DONE);
    }
}
