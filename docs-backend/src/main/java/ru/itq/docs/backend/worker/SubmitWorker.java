package ru.itq.docs.backend.worker;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.service.DocumentService;

import java.util.*;

/**
 * Регулярно проверяет БД и отправляет документы со статусом DRAFT
 * на согласование пачками по batchSize
 */
@Component
@Slf4j
public class SubmitWorker {

    private final int batchSize;
    private final DocumentService documentService;
    private final DocumentRepository repository;
    private long handledCount;

    public SubmitWorker(@Value("${backend.batchSize:10}") int batchSize,
                        @Value("${backend.pool-timeout:10000}") int poolTimeoutMs,
                        @Autowired DocumentService documentService,
                        @Autowired DocumentRepository repository) {

        this.batchSize = batchSize;
        this.documentService = documentService;
        this.repository = repository;

        log.info("Запущен SUBMIT-worker. Параметры: размер пачки - {}, цикл опроса - {} ms", batchSize, poolTimeoutMs);
    }

    @Scheduled(fixedDelayString = "${backend.pool-timeout}")
    public void process() {
        Long remains = repository.countAllByStatus(DocumentStatus.DRAFT);
        log.info("Всего согласовано документов - {}, осталось - {}", handledCount, remains);

        if (remains == 0) return;
        List<Long> batchIds =
                repository.findByStatusEquals(DocumentStatus.DRAFT, PageRequest.of(0, batchSize));

        DocumentUpdateStatusRequest updateRequest = new DocumentUpdateStatusRequest();
        Set<Long> requestIds = new HashSet<>(batchIds);
        updateRequest.setDocumentsIds(requestIds);
        updateRequest.setComment("submit worker process");

        log.info("Отправлено на согласование {} документов", requestIds.size());
        Map<Long, DocumentSubmitStatus> updateResult =
                documentService.submitDocuments(updateRequest, "submit worker");

        long successCount = updateResult.values().stream().filter(DocumentSubmitStatus.SUCCESS::equals).count();
        handledCount += successCount;
        log.info("Успешно согласовано {} документов", successCount);
    }
}
