package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Vista "view by project": una sección por proyecto, en el orden en que se crearon. */
public final class ByProject implements Grouping {
    private final Map<ProjectName, List<TaskRecord>> tasksByProject = new LinkedHashMap<>();

    @Override
    public void startProject(ProjectName project) {
        tasksByProject.put(project, new ArrayList<TaskRecord>());
    }

    @Override
    public void include(ProjectName project, Task task) {
        tasksByProject.get(project).add(task.toRecord());
    }

    @Override
    public Report report() {
        List<ReportSection> sections = new ArrayList<>();
        for (Map.Entry<ProjectName, List<TaskRecord>> entry : tasksByProject.entrySet()) {
            sections.add(new ReportSection(entry.getKey().toString(), entry.getValue()));
        }
        return new Report(sections);
    }
}
