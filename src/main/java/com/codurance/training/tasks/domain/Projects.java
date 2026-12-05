package com.codurance.training.tasks.domain;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Colección de todos los proyectos. Es la puerta de entrada al dominio. */
public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private final Clock clock; // para saber en qué día se crea cada tarea
    private long lastId = 0;

    public Projects(Clock clock) {
        this.clock = clock;
    }

    // ---- Comandos ----

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    /** Añade una tarea con el siguiente id numérico libre. */
    public void addTask(ProjectName projectName, Description description) {
        Project project = findProject(projectName);
        project.add(new Task(nextId(), description, Day.today(clock)));
    }

    /** Añade una tarea con un id elegido por el usuario (no puede estar repetido). */
    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = findProject(projectName);
        if (search(id).isPresent()) {
            throw new DuplicateTaskIdException(id);
        }
        project.add(new Task(id, description, Day.today(clock)));
    }

    public void check(TaskId id) {
        findTask(id).check();
    }

    public void uncheck(TaskId id) {
        findTask(id).uncheck();
    }

    public void assignDeadline(TaskId id, Day deadline) {
        findTask(id).assignDeadline(deadline);
    }

    public void delete(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                project.remove(task.get());
                return;
            }
        }
        throw new TaskNotFoundException(id);
    }

    // ---- Consultas ----

    public Report view(Grouping grouping) {
        for (Project project : projects.values()) {
            project.showTo(grouping);
        }
        return grouping.report();
    }

    // ---- Métodos privados ----

    private Project findProject(ProjectName name) {
        Project project = projects.get(name);
        if (project == null) {
            throw new ProjectNotFoundException(name);
        }
        return project;
    }

    private Task findTask(TaskId id) {
        Optional<Task> task = search(id);
        if (!task.isPresent()) {
            throw new TaskNotFoundException(id);
        }
        return task.get();
    }

    private Optional<Task> search(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                return task;
            }
        }
        return Optional.empty();
    }

    /** Siguiente id numérico, saltándose los que el usuario ya haya usado. */
    private TaskId nextId() {
        TaskId id;
        do {
            lastId++;
            id = new TaskId(String.valueOf(lastId));
        } while (search(id).isPresent());
        return id;
    }
}
