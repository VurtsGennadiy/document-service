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

    @Override
    @Transactional
    public DocumentDto createDocument(DocumentCreateRequest request) {
        log.debug("Запрос на создание документа: {}", request);

        Document document = mapper.toDocument(request);
        document = repository.save(document);
        DocumentDto dto = mapper.toDto(document);

        log.info("Сохранён новый документ: {}", dto);
        return dto;
    }

    @Override
    @Transactional
    public Map<Long, DocumentSubmitStatus> submitDocuments(DocumentUpdateStatusRequest request, String username) {
        List<Long> requestIds = new ArrayList<>(request.getDocumentsIds());
        log.debug("Запрос отправки на согласование документов: {}", requestIds);

        Map<Long, DocumentStatusView> docs = repository.findByIdIn(requestIds).stream()
                .collect(Collectors.toMap(DocumentStatusView::getId, Function.identity()));

        Map<Long, DocumentSubmitStatus> result = new HashMap<>(requestIds.size());
        List<Long> docsForUpdate = new ArrayList<>(requestIds.size());

        requestIds.forEach(id -> {
            DocumentStatusView doc = docs.get(id);
            if (doc == null) {
                result.put(id, DocumentSubmitStatus.NOT_FOUND);
            } else if (DocumentStatus.APPROVED.equals(doc.getStatus())
                    || DocumentStatus.SUBMITTED.equals(doc.getStatus())) {
                result.put(id, DocumentSubmitStatus.CONFLICT);
            } else {
                docsForUpdate.add(id);
            }
        });

        List<Long> updatedDocs = repository.updateStatus(docsForUpdate, DocumentStatus.SUBMITTED.name());
        updatedDocs.forEach(updatedDoc -> result.put(updatedDoc, DocumentSubmitStatus.SUCCESS));
        if (updatedDocs.size() != docsForUpdate.size()) {
            Set<Long> docsForUpdateSet = new HashSet<>(docsForUpdate);
            Set<Long> updatedDocsSet = new HashSet<>(updatedDocs);
            docsForUpdateSet.removeAll(updatedDocsSet);
            docsForUpdateSet.forEach(notUpdatedDoc -> result.put(notUpdatedDoc, DocumentSubmitStatus.CONFLICT));
        }

        log.info("Отправлены на согласование документы в количестве {}", updatedDocs.size());
        HistorySaveRequest historySaveRequest = HistorySaveRequest.builder()
                .documentsIds(updatedDocs)
                .action(DocumentAction.SUBMIT)
                .username(username)
                .comment(request.getComment())
                .build();
        historyService.saveHistory(historySaveRequest);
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
