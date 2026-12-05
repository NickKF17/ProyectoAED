package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;

/** DTO: lo que el dominio le entrega a la consola para que lo imprima. */
public final class Report {
    private final List<ReportSection> sections;

    public Report(List<ReportSection> sections) {
        this.sections = new ArrayList<>(sections);
    }

    public List<ReportSection> getSections() {
        return new ArrayList<>(sections);
    }
}
