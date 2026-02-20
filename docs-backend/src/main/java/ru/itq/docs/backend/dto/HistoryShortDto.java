package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.itq.docs.backend.entity.DocumentAction;

import java.time.ZonedDateTime;

/**
 * DTO для одной записи из истории документа.
 * Предназначен для передачи пользователю вместе с информацией о документе.
 * Не содержит идентификатор документа.
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HistoryShortDto {
    DocumentAction action;
    String initiator;
    String comment;
    ZonedDateTime changed;
}
