package ru.itq.docs.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import ru.itq.docs.backend.entity.DocumentStatus;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Информация о документе вместе с историей
 */
@Data
@Schema(description = "Информация о документе вместе с историей")
public class DocumentWithHistoryDto {

    @Schema(description = "идентификатор", example = "1")
    Long id;

    @Schema(description = "название", example = "Акт выполненных работ")
    String name;

    @Schema(description = "номер", example = "AVR-20260218-0001")
    String number;

    @Schema(description = "автор", example = "Иванов Иван")
    String author;

    @Schema(description = "статус")
    DocumentStatus status;

    @Schema(description = "время создания")
    ZonedDateTime created;

    @Schema(description = "время последнего обновления")
    ZonedDateTime updated;

    @Schema(description = "история изменений")
    List<HistoryShortDto> history;
}
