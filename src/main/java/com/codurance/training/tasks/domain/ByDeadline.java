package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Vista "view by deadline": una sección por fecha límite (de la más cercana a la más lejana) y al final las tareas sin fecha. */
public final class ByDeadline implements Grouping {
    private final Map<Day, List<TaskRecord>> tasksByDeadline = new TreeMap<>();
    private final List<TaskRecord> tasksWithoutDeadline = new ArrayList<>();

    @Override
    public void include(ProjectName project, Task task) {
        Optional<Day> deadline = task.deadline();
        if (!deadline.isPresent()) {
            tasksWithoutDeadline.add(task.toRecord());
            return;
        }
        if (!tasksByDeadline.containsKey(deadline.get())) {
            tasksByDeadline.put(deadline.get(), new ArrayList<TaskRecord>());
        }
        tasksByDeadline.get(deadline.get()).add(task.toRecord());
    }

    @Override
    public Report report() {
        List<ReportSection> sections = new ArrayList<>();
        for (Map.Entry<Day, List<TaskRecord>> entry : tasksByDeadline.entrySet()) {
            sections.add(new ReportSection(entry.getKey().toString(), entry.getValue()));
        }
        if (!tasksWithoutDeadline.isEmpty()) {
            sections.add(new ReportSection("No deadline", tasksWithoutDeadline));
        }
        return new Report(sections);
    }
}
