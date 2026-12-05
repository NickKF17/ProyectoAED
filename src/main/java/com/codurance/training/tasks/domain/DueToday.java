package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Vista "today": solo las tareas pendientes cuya fecha límite es el día indicado. */
public final class DueToday implements Grouping {
    private final Day today;
    private final List<TaskRecord> dueTasks = new ArrayList<>();

    public DueToday(Day today) {
        this.today = today;
    }

    @Override
    public void include(ProjectName project, Task task) {
        Optional<Task> due = task.pendingDueOn(today);
        if (due.isPresent()) {
            dueTasks.add(due.get().toRecord());
        }
    }

    @Override
    public Report report() {
        List<ReportSection> sections = new ArrayList<>();
        if (!dueTasks.isEmpty()) {
            sections.add(new ReportSection(today.toString(), dueTasks));
        }
        return new Report(sections);
    }
}
