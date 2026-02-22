package ru.itq.docs.backend.testconcurrecy;


import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.*;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.HistoryEntry;
import ru.itq.docs.backend.exception.ItemNotFoundException;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.repository.HistoryRepository;
import ru.itq.docs.backend.service.ApprovalRegistryService;
import ru.itq.docs.backend.service.DocumentService;

import java.util.*;
import java.util.concurrent.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConcurrentApprovalService {
    private final DocumentService documentService;
    private final ApprovalRegistryService registryService;
    private final DocumentRepository documentRepository;
    private final HistoryRepository historyRepository;
    private final EntityManager em;
    private static final String DOCUMENT_NAME = "Документ для теста конкурентного утверждения";

    public ConcurrentApprovalReport concurrentApprove(int threads, int attempts) {
        log.info("Запущено конкурентное утверждение для документа. Количество потоков: {}, попыток: {}",
                threads, attempts);

        Long documentId = prepareDocument();
        ConcurrentApprovalReport report = new ConcurrentApprovalReport();
        report.setThreads(threads);

        List<Callable<Map<Long, DocumentApproveStatus>>> tasks = new ArrayList<>(attempts);
        for (int i = 1; i <= attempts; i++) {
            final int attemptNumber = i;
            Callable<Map<Long, DocumentApproveStatus>> task = () -> {
                log.info("Попытка №{} утверждения документа id = {}", attemptNumber, documentId);

                DocumentUpdateStatusRequest approveRequest = new DocumentUpdateStatusRequest();
                approveRequest.setDocumentsIds(Set.of(documentId));
                approveRequest.setComment("Тест конкурентного утверждения");
                Map<Long, DocumentApproveStatus> result;
                result = documentService.approveDocuments(approveRequest, "Тестировщик");
                log.info("Выполнение попытки №{} завершено. Результат {}", attemptNumber, result.get(documentId));

                return result;
            };
            tasks.add(task);
        }

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<Map<Long, DocumentApproveStatus>>> futures = new ArrayList<>(attempts);
        for (var task : tasks) {
            futures.add(executor.submit(task));
        }

        for (var future : futures) {
            report.incrementAttempts();
            try {
                Map<Long, DocumentApproveStatus> attemptResult = future.get();
                DocumentApproveStatus approveStatus = attemptResult.get(documentId);
                if (DocumentApproveStatus.SUCCESS == approveStatus) {
                    report.incrementSuccessAttempts();
                } else {
                    report.incrementErrorAttempts();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Прервано выполнение попытки");
                report.incrementErrorAttempts();
            } catch (ExecutionException e) {
                log.warn("Произошла ошибка во время выполнения попытки", e);
                report.incrementErrorAttempts();
            }
        }

        executor.shutdown();
        try {
            while (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
                // завершаем выполнения задач ExecutorService
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Прервано ожидание завершения исполнения задач ExecutorService", e);
        }

        log.info("Завершено выполнение {} попыток утверждения документа", attempts);
        DocumentStatus finalStatus = checkDocument(documentId);
        report.setStatus(finalStatus);
        return report;
    }

    private DocumentStatus checkDocument(Long documentId) {
        log.info("Проверка документа после выполнения конкурентного утверждения");

        // заставляем hibernate выгрузить сущность из базы, а не из контекста персистентности
        em.detach(documentRepository.findById(documentId).orElse(null));
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ItemNotFoundException("Документ id = " + documentId + " не существует"));

        List<HistoryEntry> history = historyRepository.findByDocumentId(documentId);
        List<RegistryEntryDto> approvalsList = registryService.findAllByDocumentId(documentId);
        DocumentStatus status = document.getStatus();

        log.info("Статус документа {}", status);
        log.info("В истории документа {} записей: \n {}", history.size(), history);
        log.info("В реестре утверждений {} записей: \n {}", approvalsList.size(), approvalsList);
        return status;
    }

    private Long prepareDocument() {
        Document document = new Document();
        document.setStatus(DocumentStatus.SUBMITTED);
        document.setName("Документ для теста конкурентного утверждения");
        document.setAuthor("Тестировщик");
        document = documentRepository.saveAndFlush(document);

        log.info("Создан документ id = {} для теста конкурентного утверждения", document.getId());
        return document.getId();
    }

    @Transactional
    public void clearTestData() {
        log.info("Очистка базы данных от тестовых данных");

        List<Document> documentsForDelete = documentRepository.findAllByNameIs(DOCUMENT_NAME);
        List<Long> documentsIds = documentsForDelete.stream().map(Document::getId).toList();

        registryService.deleteAllByDocumentsIds(documentsIds);
        int deletedHistoryEntriesCount = historyRepository.deleteAllByDocumentIdIn(documentsIds);
        log.info("Удалены записи истории изменения документов в количестве: {}", deletedHistoryEntriesCount);

        int deletedDocsCount = documentRepository.deleteAllByIdIn(documentsIds);
        log.info("Удалены документы в количестве: {}", deletedDocsCount);
    }
}
