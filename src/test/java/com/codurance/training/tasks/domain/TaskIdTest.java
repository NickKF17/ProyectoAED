package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class TaskIdTest {

    @Test
    public void acceptsLettersAndDigits() {
        assertEquals("Task42", new TaskId("Task42").toString());
    }

    @Test
    public void sameTextMeansSameId() {
        assertEquals(new TaskId("abc"), new TaskId("abc"));
        assertEquals(new TaskId("abc").hashCode(), new TaskId("abc").hashCode());
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpaces() {
        new TaskId("my id");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsSpecialCharacters() {
        new TaskId("my-id!");
    }

    @Test(expected = InvalidTaskIdException.class)
    public void rejectsEmptyIds() {
        new TaskId("");
    }
}
