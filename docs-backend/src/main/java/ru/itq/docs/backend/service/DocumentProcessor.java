package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.HistorySaveRequest;
import ru.itq.docs.backend.entity.DocumentAction;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.repository.DocumentRepository;


/**
 * Вспомогательный класс для управления транзакционностью изменений статусов документов.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentProcessor {
    private final HistoryService historyService;
    private final ApprovalRegistryService registryService;
    private final DocumentRepository documentRepository;

    /**
     * Согласование одного документа.
     * В рамках одной транзакции производится обновление записи в таблице документов и запись в таблицу истории.
     * В случае неуспеха на каком либо этапе, менеджер транзакций выбросит исключение
     * и все изменения будут откачены.
     * @param documentId идентификатор документа.
     * @param comment комментарий.
     * @param username имя пользователя запросившего согласование.
     * @return успешный статус выполнения операции.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public DocumentSubmitStatus submitDocument(Long documentId, String comment, String username) {
        log.debug("Запрос на согласование документа id = {}, пользователь \"{}\", комментарий \"{} \"",
                documentId, username, comment);

        documentRepository.updateStatus(documentId, DocumentStatus.SUBMITTED.name());
        HistorySaveRequest historySaveRequest = HistorySaveRequest.builder()
                .documentId(documentId)
                .comment(comment)
                .action(DocumentAction.SUBMIT)
                .username(username)
                .build();
        historyService.saveHistory(historySaveRequest);

        log.info("Согласован документ id = {}, пользователь \"{}\", комментарий \"{} \"",
                documentId, username, comment);
        return DocumentSubmitStatus.SUCCESS;
    }

    /**
     * Утверждение одного документа.
     * В рамках одной транзакции производится обновление записи в таблице документов, запись в таблицу истории
     * и запись в реестр утверждений. В случае неуспеха на каком либо этапе, менеджер транзакций выбросит исключение
     * и все изменения будут откачены.
     * @param documentId идентификатор документа.
     * @param comment комментарий.
     * @param username имя пользователя запросившего утверждение.
     * @return успешный статус выполнения операции.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public DocumentApproveStatus approveDocument(Long documentId, String comment, String username) {
        log.debug("Запрос на утверждение документа id = {}, пользователь \"{}\", комментарий \"{} \"",
                documentId, username, comment);

        documentRepository.updateStatus(documentId, DocumentStatus.APPROVED.name());
        HistorySaveRequest historySaveRequest = HistorySaveRequest.builder()
                .documentId(documentId)
                .comment(comment)
                .action(DocumentAction.APPROVE)
                .username(username)
                .build();
        historyService.saveHistory(historySaveRequest);
        registryService.insert(documentId);

        log.info("Утвержден документ id = {}, пользователь \"{}\", комментарий \"{} \"",
                documentId, username, comment);
        return DocumentApproveStatus.SUCCESS;
    }
}
