package com.codurance.training.tasks.domain;

/**
 * DTO (registro de datos): sirve para sacar la información de una tarea hacia la
 * capa de infraestructura (la consola). Solo tiene getters, no tiene lógica.
 */
public final class TaskRecord {
    private final String id;
    private final String description;
    private final boolean done;
    private final String deadline; // vacío si la tarea no tiene fecha límite

    public TaskRecord(String id, String description, boolean done, String deadline) {
        this.id = id;
        this.description = description;
        this.done = done;
        this.deadline = deadline;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public boolean isDone() {
        return done;
    }

    public String getDeadline() {
        return deadline;
    }
}
