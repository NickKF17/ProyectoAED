package com.codurance.training.tasks.domain;

public final class TaskNotFoundException extends DomainException {
    public TaskNotFoundException(TaskId id) {
        super("Could not find a task with an ID of " + id + ".");
    }
}
