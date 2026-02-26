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
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.itq.docs.backend.dto.*;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.exception.ErrorResponse;
import ru.itq.docs.backend.service.DocumentService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/document")
@RequiredArgsConstructor
@Validated
@Tag(name = "Управление документами")
public class DocumentController {
    private final DocumentService documentService;
    private final String USERNAME_HEADER = "X-Username";

    @Operation(summary = "Создание нового документа",
    parameters = {
            @Parameter(name = USERNAME_HEADER, description = "Имя пользователя", in = ParameterIn.HEADER)
    },
    responses = {
        @ApiResponse(responseCode = "201", description = "Документ создан"),
        @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "409", description = "Нарушение целостности данных",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                        example = "{\"status\": 409, \"message\": \"Документ с указанным номером уже существует\"}")))},
    requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Данные для создания нового документа. Поле номер документа number опциональное," +
                " если не задано, то будет сгенерировано автоматически на основании текущей даты и порядкового номера."))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentDto createDocument(@RequestBody @Valid DocumentCreateRequest request,
                                      @RequestHeader(USERNAME_HEADER) @NotBlank String username) {
        return documentService.createDocument(request, username.strip());
    }

    @Operation(summary = "Отправить документы на согласование",
    parameters = {
        @Parameter(name = USERNAME_HEADER, description = "Имя пользователя", in = ParameterIn.HEADER)
    },
    responses = {
        @ApiResponse(responseCode = "200",
            content = @Content(examples = {@ExampleObject(value = "{\"1\": \"SUCCESS\", \"2\": \"NOT_FOUND\", \"3\": \"CONFLICT\"}")})),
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

    @Operation(summary = "Получить документ по id",
    description = "Получить информацию об одном документе вместе с его историей",
    parameters = {
            @Parameter(name = "documentId", description = "Идентификатор документа", in = ParameterIn.PATH)
    },
    responses = {
            @ApiResponse(responseCode = "200", description = "Документ найден"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                    example = "{ \"status\": 400, \"message\": \"documentId должно быть больше 0.\" }"))),
            @ApiResponse(responseCode = "404", description = "Документ не найден",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                    example = "{\"status\": 404, \"message\": \"Документ id = 42 не существует\"}")))
    })
    @GetMapping("/{documentId}")
    public DocumentWithHistoryDto getDocumentById(@PathVariable @Positive Long documentId) {
        return documentService.getDocument(documentId);
    }

    @Operation(summary = "Получить список документов по списку id ",
    description = "Поддерживается сортировка и пагинация.",
    parameters = {
            @Parameter(name = "ids", description = "Список идентификаторов документов"),
            @Parameter(name = "sort", description = "Поле, по которому осуществляется сортировка. Необязательный"),
            @Parameter(name = "ascending", description = "Флаг направления сортировки. true - возрастание, false - убывание. Необязательный"),
            @Parameter(name = "from", description = "Индекс первого элемента, с которого нужно вернуть. Необязательный"),
            @Parameter(name = "size", description = "Количество возвращаемых элементов. Необязательный")
    },
    responses = {
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                    example = "{ \"status\": 400, \"message\": \"Некорректное значение параметра sort\" }"))),
    })
    @GetMapping
    public List<DocumentDto> getDocumentsById(
            @RequestParam List<Long> ids,
            @RequestParam(defaultValue = "CREATED") SortField sort,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(defaultValue = "0") @PositiveOrZero Integer from,
            @RequestParam(defaultValue = "20") @Positive Integer size) {

        DocumentSearchParam param = DocumentSearchParam.builder()
                .ids(ids)
                .sortField(sort)
                .ascending(ascending)
                .from(from)
                .size(size)
                .build();

        return documentService.getDocuments(param);
    }

    @Operation(summary = "Поиск документов",
            description = "Фильтрация по полям: статус, автор, время создания. Поддерживается сортировка и пагинация.",
            parameters = {
                    @Parameter(name = "status", description = "Статус документа. Необязательный"),
                    @Parameter(name = "author", description = "Автор документа. " +
                            "Поддерживается поиск по первым символам имени, не зависит от регистра. Необязательный"),
                    @Parameter(name = "createdFrom", description = "Дата и время создания документа, с которого начинается поиск. Необязательный."),
                    @Parameter(name = "createdTo", description = "Дата и время создания документа, которым заканчивается поиск. Необязательный"),
                    @Parameter(name = "sort", description = "Поле, по которому осуществляется сортировка. Необязательный"),
                    @Parameter(name = "ascending", description = "Флаг направления сортировки. true - возрастание, false - убывание. Необязательный"),
                    @Parameter(name = "from", description = "Индекс первого элемента, с которого нужно вернуть. Необязательный"),
                    @Parameter(name = "size", description = "Количество возвращаемых элементов. Необязательный")
            },
            responses = {
                    @ApiResponse(responseCode = "200"),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                                    example = "{ \"status\": 400, \"message\": \"Некорректное значение параметра sort\" }"))),
            })
    @GetMapping("/search")
    public List<DocumentDto> findDocuments(
            @RequestParam(defaultValue = "CREATED") SortField sort,
            @RequestParam(defaultValue = "false") boolean ascending,
            @RequestParam(defaultValue = "0") @PositiveOrZero Integer from,
            @RequestParam(defaultValue = "20") @Positive Integer size,
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createdTo)
    {

        DocumentSearchParam param = DocumentSearchParam.builder()
                .sortField(sort)
                .ascending(ascending)
                .from(from)
                .size(size)
                .status(status)
                .author(author)
                .createdTo(createdTo)
                .createdFrom(createdFrom)
                .build();

        return documentService.findDocuments(param);
    }

    @Operation(summary = "Отправить документы на утверждение",
    parameters = {
        @Parameter(name = USERNAME_HEADER, description = "Имя пользователя", in = ParameterIn.HEADER)
    },
    responses = {
        @ApiResponse(responseCode = "200",
            content = @Content(examples = {@ExampleObject(value = "{\"1\": \"SUCCESS\", \"2\": \"NOT_FOUND\", \"3\": \"CONFLICT\", \"4\": \"REGISTRY_ERROR\"}")})),
        @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class),
                examples = {
                    @ExampleObject(name = "Некорректный размер списка идентификаторов",
                            value = "{ \"status\": 400, \"message\": \"Поле documentsIds размер должен находиться в диапазоне от 1 до 1000.\" }"),
                    @ExampleObject(name = "Отсутствует заголовок авторизации",
                            value = "{ \"status\": 400, \"message\": \"Required request header 'X_Username' for method parameter type String is not present\" }")}))
    },
    requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Список идентификаторов документов, которые необходимо отправить на утверждение. От 1 до 1000 элементов."))
    @PatchMapping("/approve")
    public Map<Long, DocumentApproveStatus> approveDocuments(@RequestBody @Valid DocumentUpdateStatusRequest request,
                                                             @RequestHeader(USERNAME_HEADER) @NotBlank String username) {
        return documentService.approveDocuments(request, username.strip());
    }
}
