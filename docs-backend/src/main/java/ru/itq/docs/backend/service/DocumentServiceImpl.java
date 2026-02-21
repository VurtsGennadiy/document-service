package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.*;
import ru.itq.docs.backend.entity.*;
import ru.itq.docs.backend.exception.ItemNotFoundException;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.repository.DocumentSpecifications;
import ru.itq.docs.backend.util.mapper.DocumentMapper;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;
    private final HistoryService historyService;
    private final DocumentMapper mapper;
    private final DocumentProcessor documentProcessor;

    @Override
    @Transactional
    public DocumentDto createDocument(DocumentCreateRequest request, String username) {
        log.debug("Запрос на создание документа: {}", request);

        Document document = mapper.toDocument(request, username);
        document = repository.save(document);
        DocumentDto dto = mapper.toDto(document);

        log.info("Сохранён новый документ: {}", dto);
        return dto;
    }

    /**
     * Согласование пачки документов.
     * Обработка каждого документа осуществляется атомарно.
     * @param request запрос на согласование, содержит список идентификаторов документов, а также общий комментарий для всех.
     * @param username имя пользователя, запросившего согласование.
     * @return {@code Map<Long, DocumentSubmitStatus>} результат выполнения для каждого документа.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<Long, DocumentSubmitStatus> submitDocuments(DocumentUpdateStatusRequest request, String username) {
        List<Long> requestIds = new ArrayList<>(request.getDocumentsIds());
        log.debug("Запрос согласования документов: {}", requestIds);

        Map<Long, DocumentStatusView> docs = repository.findByIdIn(requestIds).stream()
                .collect(Collectors.toMap(DocumentStatusView::getId, Function.identity()));

        Map<Long, DocumentSubmitStatus> result = new HashMap<>(requestIds.size());
        List<Long> docsForUpdate = new ArrayList<>(requestIds.size());

        requestIds.forEach(id -> {
            DocumentStatusView doc = docs.get(id);
            if (doc == null) {
                result.put(id, DocumentSubmitStatus.NOT_FOUND);
                log.info("Документ id = {} не найден, согласование невозможно", id);
            } else if (!DocumentStatus.DRAFT.equals(doc.getStatus())) {
                result.put(id, DocumentSubmitStatus.CONFLICT);
                log.info("Документ id = {} не в статусе DRAFT, согласование невозможно", id);
            } else {
                docsForUpdate.add(id);
                log.info("Документ id = {} отправлен на согласование", id);
            }
        });

        for (Long documentId : docsForUpdate) {
            try {
                DocumentSubmitStatus status = documentProcessor.submitDocument(documentId, request.getComment(), username);
                result.put(documentId, status);
            } catch (Exception e) {
                result.put(documentId, DocumentSubmitStatus.CONFLICT);
                log.error("Ошибка согласования документа", e);
            }
        }

        return result;
    }

    /**
     * Утверждение пачки документов.
     * Обработка каждого документа осуществляется атомарно.
     * @param request запрос на утверждение, содержит список идентификаторов документов, а также общий комментарий для всех.
     * @param username имя пользователя, запросившего утверждение.
     * @return {@code Map<Long, DocumentApproveStatus>} результат выполнения для каждого документа.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<Long, DocumentApproveStatus> approveDocuments(DocumentUpdateStatusRequest request, String username) {
        List<Long> requestIds = new ArrayList<>(request.getDocumentsIds());
        log.debug("Запрос утверждения документов: {}", requestIds);

        Map<Long, DocumentStatusView> docs = repository.findByIdIn(requestIds).stream()
                .collect(Collectors.toMap(DocumentStatusView::getId, Function.identity()));

        Map<Long, DocumentApproveStatus> result = new HashMap<>(requestIds.size());
        List<Long> docsForUpdate = new ArrayList<>(requestIds.size());

        requestIds.forEach(id -> {
            DocumentStatusView doc = docs.get(id);
            if (doc == null) {
                result.put(id, DocumentApproveStatus.NOT_FOUND);
                log.info("Документ id = {} не найден, утверждение невозможно", id);
            } else if (!DocumentStatus.SUBMITTED.equals(doc.getStatus())) {
                result.put(id, DocumentApproveStatus.CONFLICT);
                log.info("Документ id = {} не в статусе SUBMITTED, утверждение невозможно", id);
            } else {
                docsForUpdate.add(id);
                log.info("Документ id = {} отправлен на утверждение", id);
            }
        });

        for (Long documentId : docsForUpdate) {
            try {
                DocumentApproveStatus status = documentProcessor.approveDocument(documentId, request.getComment(), username);
                result.put(documentId, status);
            } catch (Exception e) {
                result.put(documentId, DocumentApproveStatus.REGISTRY_ERROR);
                log.error("Ошибка утверждения документа", e);
            }
        }

        return result;
    }

    /**
     * Получить один документ по id вместе с его историей
     */
    @Override
    @Transactional(readOnly = true)
    public DocumentWithHistoryDto getDocument(Long documentId) {
        log.debug("Получить документ id = {} с историей", documentId);

        Document document = repository.findById(documentId)
                .orElseThrow(() -> new ItemNotFoundException("Документ id = " + documentId + " не существует"));
        List<HistoryDto> history = historyService.getHistory(documentId);

        return mapper.documentWithHistory(document, history);
    }

    /**
     * Получить список документов по id.
     * Поддерживается сортировка и пагинация.
     * @param param параметры сортировки и пагинации
     * @return отсортированный список документов
     */
    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> getDocuments(DocumentSearchParam param) {
        log.debug("Получить список документов {}", param);
        Page<Document> page = repository.findByIdIn(param.getIds(), param.getPageable());
        return page.stream().map(mapper::toDto).toList();
    }

    /**
     * Поиск документов по условиям фильтрации.
     * Поддерживается сортировка и пагинация.
     * @param param параметры фильтрации, сортировки и пагинации.
     * @return отсортированный список документов.
     */
    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> findDocuments(DocumentSearchParam param) {
        log.debug("Поиск документов {}", param);
        Page<Document> page = repository.findAll(DocumentSpecifications.documentSearchSpec(param), param.getPageable());
        return page.stream().map(mapper::toDto).toList();
    }
}
