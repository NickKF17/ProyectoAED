package com.codurance.training.tasks.domain;

public final class DuplicateTaskIdException extends DomainException {
    public DuplicateTaskIdException(TaskId id) {
        super("A task with the ID \"" + id + "\" already exists.");
    }
}
