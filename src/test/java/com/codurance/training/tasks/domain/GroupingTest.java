package com.codurance.training.tasks.domain;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public final class GroupingTest {
    private SettableClock clock;
    private Projects projects;

    @Before
    public void createProjectsWithTasksCreatedOnDifferentDays() {
        clock = new SettableClock("2026-12-03");
        projects = new Projects(clock);
        projects.addProject(new ProjectName("work"));
        projects.addProject(new ProjectName("home"));
        projects.addProject(new ProjectName("empty"));

        projects.addTask(new ProjectName("work"), new Description("a"));
        clock.setDate("2026-12-01");
        projects.addTask(new ProjectName("home"), new Description("b"));
        projects.addTask(new ProjectName("work"), new Description("c"));
    }

    private static Day day(int dayOfMonth) {
        return new Day(LocalDate.of(2026, 12, dayOfMonth));
    }

    @Test
    public void byProjectKeepsTheCreationOrderOfProjectsEvenIfTheyAreEmpty() {
        Report report = projects.view(new ByProject());

        assertEquals(3, report.getSections().size());
        assertEquals("work", report.getSections().get(0).getTitle());
        assertEquals("home", report.getSections().get(1).getTitle());
        assertEquals("empty", report.getSections().get(2).getTitle());
        assertEquals(2, report.getSections().get(0).getTasks().size());
    }

    @Test
    public void byCreationDateOrdersDaysFromOldestToNewest() {
        Report report = projects.view(new ByCreationDate());

        assertEquals(2, report.getSections().size());
        assertEquals("2026-12-01", report.getSections().get(0).getTitle());
        assertEquals(2, report.getSections().get(0).getTasks().size());
        assertEquals("2026-12-03", report.getSections().get(1).getTitle());
        assertEquals("a", report.getSections().get(1).getTasks().get(0).getDescription());
    }

    @Test
    public void byDeadlineOrdersDeadlinesAndPutsTasksWithoutDeadlineAtTheEnd() {
        projects.assignDeadline(new TaskId("1"), day(20));
        projects.assignDeadline(new TaskId("2"), day(10));

        Report report = projects.view(new ByDeadline());

        assertEquals(3, report.getSections().size());
        assertEquals("2026-12-10", report.getSections().get(0).getTitle());
        assertEquals("2026-12-20", report.getSections().get(1).getTitle());
        assertEquals("No deadline", report.getSections().get(2).getTitle());
        assertEquals("c", report.getSections().get(2).getTasks().get(0).getDescription());
    }

    @Test
    public void byDeadlineHasNoNoDeadlineSectionWhenAllTasksHaveADeadline() {
        projects.assignDeadline(new TaskId("1"), day(20));
        projects.assignDeadline(new TaskId("2"), day(20));
        projects.assignDeadline(new TaskId("3"), day(20));

        assertEquals(1, projects.view(new ByDeadline()).getSections().size());
    }
}
