package ru.itq.docs.backend.entity;

/**
 * Перечисление для возможных статусов в результате выполнения операции утверждения документа.
 */
public enum DocumentApproveStatus {
    SUCCESS,
    CONFLICT,
    NOT_FOUND,
    REGISTRY_ERROR
}
