package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

/** DTO: un título y las tareas que van debajo de él. */
public final class ReportSection {
    private final String title;
    private final List<TaskRecord> tasks;

    public ReportSection(String title, List<TaskRecord> tasks) {
        this.title = title;
        this.tasks = new ArrayList<>(tasks);
    }

    public String getTitle() {
        return title;
    }

    public List<TaskRecord> getTasks() {
        return new ArrayList<>(tasks);
    }
}
