package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Report;
import com.codurance.training.tasks.domain.ReportSection;
import com.codurance.training.tasks.domain.TaskRecord;

import java.io.PrintWriter;

/** Infraestructura: sabe escribir un Report por consola. */
public final class ReportPrinter {
    private final PrintWriter out;

    public ReportPrinter(PrintWriter out) {
        this.out = out;
    }

    public void print(Report report) {
        for (ReportSection section : report.getSections()) {
            out.println(section.getTitle());
            for (TaskRecord task : section.getTasks()) {
                out.printf("    [%c] %s: %s%n", (task.isDone() ? 'x' : ' '), task.getId(), task.getDescription());
            }
            out.println();
        }
    }
}
