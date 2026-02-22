package ru.itq.docs.backend.testconcurrecy;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.itq.docs.backend.entity.DocumentStatus;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@Schema(description = "Результат выполнения теста конкурентного утверждения")
public class ConcurrentApprovalReport {

    @Schema(description = "количество потоков", example = "100")
    int threads;

    @Schema(description = "количество попыток", example = "100")
    int allAttempts;

    @Schema(description = "неуспешных попыток", example = "99")
    int errorAttempts;

    @Schema(description = "успешных попыток", example = "1")
    int successAttempts;

    @Schema(description = "финальный статус документа", example = "APPROVED")
    DocumentStatus status;

    public void incrementAttempts() {
        allAttempts++;
    }

    public void incrementSuccessAttempts() {
        successAttempts++;
    }

    public void incrementErrorAttempts() {
        errorAttempts++;
    }
}
