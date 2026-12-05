package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Entidad: un proyecto con su lista de tareas. */
public final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    public Project(ProjectName name) {
        this.name = name;
    }

    public void add(Task task) {
        tasks.add(task);
    }

    public void remove(Task task) {
        tasks.remove(task);
    }

    public Optional<Task> find(TaskId id) {
        for (Task task : tasks) {
            Optional<Task> found = task.withId(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    /** Le enseña al Grouping el proyecto y todas sus tareas. */
    public void showTo(Grouping grouping) {
        grouping.startProject(name);
        for (Task task : tasks) {
            grouping.include(name, task);
        }
    }
}
