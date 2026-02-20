package ru.itq.docs.backend.dto;

import lombok.Getter;

/**
 * Перечисление полей сущности Document, по которым возможна сортировка.
 */

@Getter
public enum SortField {
    STATUS("status"),
    AUTHOR("author"),
    NAME("name"),
    CREATED("created"),
    UPDATED("updated");

    private final String entityField;

    SortField(String entityField) {
        this.entityField = entityField;
    }
}
