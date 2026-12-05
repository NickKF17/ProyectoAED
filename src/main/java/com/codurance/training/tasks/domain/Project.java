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

    public Optional<Task> find(TaskId id) {
        for (Task task : tasks) {
            Optional<Task> found = task.withId(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    public ReportSection toSection() {
        List<TaskRecord> records = new ArrayList<>();
        for (Task task : tasks) {
            records.add(task.toRecord());
        }
        return new ReportSection(name.toString(), records);
    }
}
