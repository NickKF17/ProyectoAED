package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Colección de todos los proyectos. Es la puerta de entrada al dominio. */
public final class Projects {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private long lastId = 0;

    // ---- Comandos ----

    public void addProject(ProjectName name) {
        projects.put(name, new Project(name));
    }

    public void addTask(ProjectName projectName, Description description) {
        Project project = projects.get(projectName);
        if (project == null) {
            throw new ProjectNotFoundException(projectName);
        }
        project.add(new Task(nextId(), description));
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

    // ---- Consultas ----

    public Report view(Grouping grouping) {
        for (Project project : projects.values()) {
            project.showTo(grouping);
        }
        return grouping.report();
    }

    // ---- Métodos privados ----

    private Task findTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                return task.get();
            }
        }
        throw new TaskNotFoundException(id);
    }

    private TaskId nextId() {
        lastId++;
        return new TaskId(String.valueOf(lastId));
    }
}
