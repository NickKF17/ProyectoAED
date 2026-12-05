package com.codurance.training.tasks.domain;

import java.util.Optional;

/** Entidad: una tarea. Su estado es privado y solo se cambia con sus métodos. */
public final class Task {
    private enum Status { PENDING, DONE }

    private final TaskId id;
    private final Description description;
    private final Day createdOn;
    private Status status = Status.PENDING;
    private Optional<Day> deadline = Optional.empty();

    public Task(TaskId id, Description description, Day createdOn) {
        this.id = id;
        this.description = description;
        this.createdOn = createdOn;
    }

    // ---- Comandos (cambian la tarea y no devuelven nada) ----

    public void check() {
        status = Status.DONE;
    }

    public void uncheck() {
        status = Status.PENDING;
    }

    public void assignDeadline(Day newDeadline) {
        deadline = Optional.of(newDeadline);
    }

    // ---- Consultas (no cambian nada) ----

    /** Devuelve esta misma tarea si tiene ese id; si no, devuelve vacío. */
    public Optional<Task> withId(TaskId searchedId) {
        if (id.equals(searchedId)) {
            return Optional.of(this);
        }
        return Optional.empty();
    }

    /** Devuelve esta tarea si está pendiente y su fecha límite es ese día; si no, vacío. */
    public Optional<Task> pendingDueOn(Day day) {
        if (status == Status.PENDING && deadline.equals(Optional.of(day))) {
            return Optional.of(this);
        }
        return Optional.empty();
    }

    public Day createdOn() {
        return createdOn;
    }

    public Optional<Day> deadline() {
        return deadline;
    }

    public TaskRecord toRecord() {
        String deadlineText = "";
        if (deadline.isPresent()) {
            deadlineText = deadline.get().toString();
        }
        return new TaskRecord(id.toString(), description.toString(), status == Status.DONE, deadlineText);
    }
}
