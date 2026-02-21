package ru.itq.docs.backend.exception;

/**
 * Исключения связанные с реестром утверждений
 */
public class ApprovalRegistryException extends RuntimeException {
    public ApprovalRegistryException(Throwable cause) {
        super(cause);
    }
}