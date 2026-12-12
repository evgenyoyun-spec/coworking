package ru.edu.coworking.common.exception;

public class ReferencedEntityException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReferencedEntityException(String message) {
        super(message);
    }
}
