package ru.itq.docs.backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.exception.ErrorResponse;
import ru.itq.docs.backend.service.DocumentService;

import java.util.ArrayList;
import java.util.Map;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
@Validated
@Tag(name = "Документы")
public class DocumentController {
    private final DocumentService documentService;
    private final String USERNAME_HEADER = "X_Username";


    // TODO передать инициатора в заголовке
    // TODO ошибка уникальности номера
    @Operation(summary = "Создание нового документа",
            responses = {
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

    @Operation(summary = "Отправить документы на согласование",
    parameters = {
        @Parameter(name = "X_Username", description = "Имя пользователя", in = ParameterIn.HEADER)
    },
    responses = {
        @ApiResponse(responseCode = "200"),
        @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class),
            examples = {
                @ExampleObject(name = "Некорректный размер списка идентификаторов",
                    value = "{ \"status\": 400, \"message\": \"Поле documentsIds размер должен находиться в диапазоне от 1 до 1000.\" }"),
                @ExampleObject(name = "Отсутствует заголовок авторизации",
                    value = "{ \"status\": 400, \"message\": \"Required request header 'X_Username' for method parameter type String is not present\" }")}))
    },
    requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Список идентификаторов документов, которые необходимо отправить на согласование. От 1 до 1000 элементов."))
    @PatchMapping("/submit")
    public Map<Long, DocumentSubmitStatus> submitDocuments(@RequestBody @Valid DocumentUpdateStatusRequest request,
                                                           @RequestHeader(USERNAME_HEADER) @NotBlank String username) {
        return documentService.submitDocuments(request, username.strip());
    }
}
