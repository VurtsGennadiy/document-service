package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.itq.docs.backend.entity.DocumentAction;


/**
 * Запрос на добавление действия с документами в историю
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class HistorySaveRequest {
    Long documentId;
    DocumentAction action;
    String username;
    String comment;
}
