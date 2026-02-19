package ru.itq.docs.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * DTO для создания нового документа
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Данные для создания нового документа")
public class DocumentCreateRequest {

    @Schema(description = "номер документа", example = "AVR-20260218-0001")
    String number;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "название документа", example = "Акт выполненных работ")
    String name;

    @NotBlank
    @Size(max = 50)
    @Schema(description = "имя автора документа", example = "Иванов Иван")
    String author;
}
