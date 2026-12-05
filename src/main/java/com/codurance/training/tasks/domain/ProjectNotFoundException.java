package com.codurance.training.tasks.domain;

public final class ProjectNotFoundException extends DomainException {
    public ProjectNotFoundException(ProjectName name) {
        super("Could not find a project with the name \"" + name + "\".");
    }
}
