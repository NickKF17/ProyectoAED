package com.codurance.training.tasks.domain;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public final class DueTodayTest {
    private static final Day TODAY = new Day(LocalDate.of(2026, 12, 4));
    private static final Day TOMORROW = new Day(LocalDate.of(2026, 12, 5));

    private Projects projects;

    @Before
    public void createProjects() {
        projects = new Projects(new SettableClock("2026-12-04"));
        projects.addProject(new ProjectName("work"));
        projects.addTask(new ProjectName("work"), new Description("due today"));
        projects.addTask(new ProjectName("work"), new Description("due tomorrow"));
        projects.addTask(new ProjectName("work"), new Description("no deadline"));
        projects.addTask(new ProjectName("work"), new Description("done today"));
        projects.assignDeadline(new TaskId("1"), TODAY);
        projects.assignDeadline(new TaskId("2"), TOMORROW);
        projects.assignDeadline(new TaskId("4"), TODAY);
        projects.check(new TaskId("4"));
    }

    @Test
    public void onlyPendingTasksWithDeadlineTodayAreIncluded() {
        Report report = projects.view(new DueToday(TODAY));

        assertEquals(1, report.getSections().size());
        assertEquals(1, report.getSections().get(0).getTasks().size());
        assertEquals("due today", report.getSections().get(0).getTasks().get(0).getDescription());
    }

    @Test
    public void thereIsNoSectionWhenNothingIsDue() {
        Report report = projects.view(new DueToday(new Day(LocalDate.of(2030, 1, 1))));

        assertEquals(0, report.getSections().size());
    }
}
