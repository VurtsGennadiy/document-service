package ru.itq.docs.backend.entity;

/**
 * Перечисление для возможных статусов в результате выполнения операции отправки документа на согласование.
 */
public enum DocumentSubmitStatus {
    SUCCESS,
    CONFLICT,
    NOT_FOUND
}
