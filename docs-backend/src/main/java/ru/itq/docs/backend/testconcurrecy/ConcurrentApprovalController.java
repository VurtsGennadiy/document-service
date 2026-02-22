package ru.itq.docs.backend.testconcurrecy;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.itq.docs.backend.exception.ErrorResponse;

@RestController
@RequestMapping("/concurrent")
@RequiredArgsConstructor
@Validated
@Tag(name = "Проверка конкурентного утверждения")
public class ConcurrentApprovalController {
    private final ConcurrentApprovalService service;

    @Operation(summary = "Запустить проверку конкурентного утверждения",
    parameters = {
            @Parameter(name = "threads", description = "Количество параллельных потоков"),
            @Parameter(name = "attempts", description = "Общее количество попыток")
    },
    responses = {
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class,
                            example = "{\"status\": 400, \"message\": \"threads должно быть больше 0.\"}")))})
    @GetMapping
    public ConcurrentApprovalReport testConcurrentApproval(@RequestParam @Positive Integer threads,
                                                           @RequestParam @Positive Integer attempts) {
        return service.concurrentApprove(threads, attempts);
    }

    @Operation(summary = "Удалить тестовые данные")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearTestData() {
        service.clearTestData();
    }
}

