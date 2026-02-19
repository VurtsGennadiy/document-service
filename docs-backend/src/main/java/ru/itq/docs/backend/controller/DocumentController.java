package ru.itq.docs.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.exception.ErrorResponse;
import ru.itq.docs.backend.service.DocumentService;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
@Tag(name = "Документы")
public class DocumentController {
    private final DocumentService documentService;

    // TODO ошибка уникальности номера
    @Operation(summary = "Создание нового документа", responses = {
            @ApiResponse(responseCode = "201", description = "Документ создан"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))},
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Данные для создания нового документа. Поле номер документа number опциональное," +
                            " если не задано, то будет сгенерировано автоматически на основании текущей даты и порядкового номера."))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto createDocument(@RequestBody @Valid DocumentCreateRequest request) {
        return documentService.createDocument(request);
    }
}
