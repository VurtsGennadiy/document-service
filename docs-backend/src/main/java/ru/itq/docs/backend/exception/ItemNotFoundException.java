package ru.itq.docs.backend.exception;

/**
 * Выбрасывается, когда сущность не найдена в базе данных
 */
public class ItemNotFoundException extends RuntimeException {
    public ItemNotFoundException(String message) {
        super(message);
    }
}
