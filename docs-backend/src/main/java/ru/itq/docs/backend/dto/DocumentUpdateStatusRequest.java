package ru.itq.docs.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

/**
 * DTO запроса на изменение статуса документов.
 * Используется в запросах на согласование и утверждение документов.
 * Содержит Set идентификаторов для того, чтобы исключить дубликаты.
 * Размер коллекции от 1 до 1000 элементов.
 */

@Data
@Schema(description = "Запрос для обновления статуса документов")
public class DocumentUpdateStatusRequest {

    @Size(min = 1, max = 1000)
    @Schema(description = "Список идентификаторов документов", example = "[1, 2, 3, 4, 5]")
    private Set<Long> documentsIds;

    @Schema(description = "Комментарий")
    private String comment;
}
