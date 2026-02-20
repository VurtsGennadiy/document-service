package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.itq.docs.backend.entity.DocumentAction;

import java.util.List;

/**
 * Запрос на добавление действия с документами в историю
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class HistorySaveRequest {
    List<Long> documentsIds;
    DocumentAction action;
    String username;
    String comment;
}
