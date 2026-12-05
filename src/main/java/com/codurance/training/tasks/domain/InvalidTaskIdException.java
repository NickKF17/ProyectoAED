package com.codurance.training.tasks.domain;

public final class InvalidTaskIdException extends DomainException {
    public InvalidTaskIdException(String text) {
        super("Invalid task ID \"" + text + "\". Use only letters and digits (no spaces or special characters).");
    }
}
