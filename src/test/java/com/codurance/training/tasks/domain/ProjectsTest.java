package com.codurance.training.tasks.domain;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

public final class ProjectsTest {
    private Projects projects;

    @Before
    public void createProjects() {
        projects = new Projects(new SettableClock("2026-12-04"));
        projects.addProject(new ProjectName("work"));
    }

    private String titleOfSection(int position) {
        return projects.view(new ByProject()).getSections().get(position).getTitle();
    }

    private TaskRecord taskAt(int position) {
        return projects.view(new ByProject()).getSections().get(0).getTasks().get(position);
    }

    @Test
    public void tasksGetSequentialIds() {
        projects.addTask(new ProjectName("work"), new Description("first"));
        projects.addTask(new ProjectName("work"), new Description("second"));

        assertEquals("1", taskAt(0).getId());
        assertEquals("2", taskAt(1).getId());
    }

    @Test
    public void newTasksAreNotDone() {
        projects.addTask(new ProjectName("work"), new Description("first"));

        assertEquals(false, taskAt(0).isDone());
    }

    @Test
    public void checkAndUncheckChangeTheTask() {
        projects.addTask(new ProjectName("work"), new Description("first"));

        projects.check(new TaskId("1"));
        assertEquals(true, taskAt(0).isDone());

        projects.uncheck(new TaskId("1"));
        assertEquals(false, taskAt(0).isDone());
    }

    @Test(expected = ProjectNotFoundException.class)
    public void cannotAddATaskToAMissingProject() {
        projects.addTask(new ProjectName("nope"), new Description("first"));
    }

    @Test(expected = TaskNotFoundException.class)
    public void cannotCheckAMissingTask() {
        projects.check(new TaskId("99"));
    }

    @Test
    public void sectionsKeepTheOrderInWhichProjectsWereCreated() {
        projects.addProject(new ProjectName("home"));

        assertEquals("work", titleOfSection(0));
        assertEquals("home", titleOfSection(1));
    }

    @Test
    public void tasksStartWithoutDeadline() {
        projects.addTask(new ProjectName("work"), new Description("first"));

        assertEquals("", taskAt(0).getDeadline());
    }

    @Test
    public void aDeadlineCanBeAssignedToATask() {
        projects.addTask(new ProjectName("work"), new Description("first"));

        projects.assignDeadline(new TaskId("1"), new Day(LocalDate.of(2026, 12, 5)));

        assertEquals("2026-12-05", taskAt(0).getDeadline());
    }

    @Test(expected = TaskNotFoundException.class)
    public void cannotAssignADeadlineToAMissingTask() {
        projects.assignDeadline(new TaskId("99"), new Day(LocalDate.of(2026, 12, 5)));
    }

    @Test
    public void aTaskCanBeAddedWithACustomId() {
        projects.addTask(new ProjectName("work"), new TaskId("abc"), new Description("first"));

        assertEquals("abc", taskAt(0).getId());
    }

    @Test(expected = DuplicateTaskIdException.class)
    public void customIdsCannotBeRepeated() {
        projects.addTask(new ProjectName("work"), new TaskId("abc"), new Description("first"));
        projects.addTask(new ProjectName("work"), new TaskId("abc"), new Description("second"));
    }

    @Test
    public void automaticIdsSkipCustomIdsAlreadyInUse() {
        projects.addTask(new ProjectName("work"), new TaskId("1"), new Description("custom"));
        projects.addTask(new ProjectName("work"), new Description("automatic"));

        assertEquals("2", taskAt(1).getId());
    }

    @Test
    public void deleteRemovesOnlyThatTask() {
        projects.addTask(new ProjectName("work"), new Description("first"));
        projects.addTask(new ProjectName("work"), new Description("second"));

        projects.delete(new TaskId("1"));

        assertEquals(1, projects.view(new ByProject()).getSections().get(0).getTasks().size());
        assertEquals("2", taskAt(0).getId());
    }

    @Test(expected = TaskNotFoundException.class)
    public void cannotDeleteAMissingTask() {
        projects.delete(new TaskId("99"));
    }
}
