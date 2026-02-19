package ru.itq.docs.backend.exception;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "Сведения об ошибке")
@Data
public class ErrorResponse {

    @Schema(description = "Статус код", example = "400")
    private final int status;

    @Schema(description = "Описание ошибки", example = "Поле name не должно быть пустым.")
    private final String message;

}
