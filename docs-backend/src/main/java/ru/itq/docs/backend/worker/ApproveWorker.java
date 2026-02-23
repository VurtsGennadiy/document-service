package ru.itq.docs.backend.worker;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.service.DocumentService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Регулярно проверяет БД и отправляет документы со статусом SUBMITTED
 * на утверждение пачками по batchSize
 */
@Component
@Slf4j
public class ApproveWorker {

    private final int batchSize;
    private final DocumentService documentService;
    private final DocumentRepository repository;
    private long handledCount;

    public ApproveWorker(@Value("${backend.batchSize:10}") int batchSize,
                        @Value("${backend.pool-timeout:10000}") int poolTimeoutMs,
                        @Autowired DocumentService documentService,
                        @Autowired DocumentRepository repository) {

        this.batchSize = batchSize;
        this.documentService = documentService;
        this.repository = repository;

        log.info("Запущен APPROVE-worker. Параметры: размер пачки - {}, цикл опроса - {} ms", batchSize, poolTimeoutMs);
    }

    @Scheduled(fixedDelayString = "${backend.pool-timeout}", initialDelay = 5000)
    public void process() {
        Long remains = repository.countAllByStatus(DocumentStatus.SUBMITTED);
        log.info("Всего утверждено документов - {}, осталось - {}", handledCount, remains);

        if (remains == 0) return;
        List<Long> batchIds =
                repository.findByStatusEquals(DocumentStatus.SUBMITTED, PageRequest.of(0, batchSize));

        DocumentUpdateStatusRequest updateRequest = new DocumentUpdateStatusRequest();
        Set<Long> requestIds = new HashSet<>(batchIds);
        updateRequest.setDocumentsIds(requestIds);
        updateRequest.setComment("approve worker process");

        log.info("Отправлено на утверждение {} документов", requestIds.size());
        Map<Long, DocumentApproveStatus> updateResult =
                documentService.approveDocuments(updateRequest, "approve worker");

        long successCount = updateResult.values().stream().filter(DocumentApproveStatus.SUCCESS::equals).count();
        handledCount += successCount;
        log.info("Успешно утверждено {} документов", successCount);
    }
}
