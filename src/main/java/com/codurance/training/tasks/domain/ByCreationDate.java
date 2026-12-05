package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Vista "view by date": una sección por día de creación, del más antiguo al más reciente. */
public final class ByCreationDate implements Grouping {
    // TreeMap mantiene las claves (los días) ordenadas automáticamente
    private final Map<Day, List<TaskRecord>> tasksByDay = new TreeMap<>();

    @Override
    public void include(ProjectName project, Task task) {
        Day day = task.createdOn();
        if (!tasksByDay.containsKey(day)) {
            tasksByDay.put(day, new ArrayList<TaskRecord>());
        }
        tasksByDay.get(day).add(task.toRecord());
    }

    @Override
    public Report report() {
        List<ReportSection> sections = new ArrayList<>();
        for (Map.Entry<Day, List<TaskRecord>> entry : tasksByDay.entrySet()) {
            sections.add(new ReportSection(entry.getKey().toString(), entry.getValue()));
        }
        return new Report(sections);
    }
}
