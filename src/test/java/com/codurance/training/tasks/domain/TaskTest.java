package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class TaskTest {
    private final Task task = new Task(new TaskId("7"), new Description("Write tests"), new Day(LocalDate.of(2026, 12, 4)));

    @Test
    public void startsPending() {
        assertFalse(task.toRecord().isDone());
    }

    @Test
    public void canBeCheckedAndUnchecked() {
        task.check();
        assertTrue(task.toRecord().isDone());

        task.uncheck();
        assertFalse(task.toRecord().isDone());
    }

    @Test
    public void exportsItsDataToARecord() {
        assertEquals("7", task.toRecord().getId());
        assertEquals("Write tests", task.toRecord().getDescription());
    }

    @Test
    public void isFoundOnlyByItsOwnId() {
        assertTrue(task.withId(new TaskId("7")).isPresent());
        assertFalse(task.withId(new TaskId("8")).isPresent());
    }

    @Test
    public void remembersTheDayItWasCreated() {
        assertEquals(new Day(LocalDate.of(2026, 12, 4)), task.createdOn());
    }
}
