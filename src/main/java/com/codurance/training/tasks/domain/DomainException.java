package com.codurance.training.tasks.domain;

/** Error de negocio: el mensaje se le enseña al usuario tal cual. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}
