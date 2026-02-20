package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.HistorySaveRequest;
import ru.itq.docs.backend.entity.HistoryEntry;
import ru.itq.docs.backend.repository.HistoryRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HistoryServiceImpl implements HistoryService {
    private final HistoryRepository repository;

    /**
     * Сохранение действий с документами в историю.
     * Данный метод не изменяет статус документа.
     * Метод должен вызываться только в рамках существующей транзакции из DocumentService
     */
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void saveHistory(HistorySaveRequest request) {
        List<Long> documentsIds = request.getDocumentsIds();
        log.debug("Запрос на сохранение в историю документов новых записей: " +
                        "количество {}, действие {}, инициатор \"{}\", комментарий \"{}\"",
                documentsIds.size(), request.getAction(), request.getUsername(), request.getComment());

        List<HistoryEntry> entries = new ArrayList<>(documentsIds.size());
        documentsIds.forEach(documentId -> {
            entries.add(HistoryEntry.builder()
                    .documentId(documentId)
                    .action(request.getAction())
                    .initiator(request.getUsername())
                    .comment(request.getComment())
                    .build());
        });
        repository.saveAll(entries);
        log.info("В историю документов сохранены новые записи: " +
                        "количество {}, действие {}, инициатор \"{}\", комментарий \"{}\"",
                documentsIds.size(), request.getAction(), request.getUsername(), request.getComment());
    }
}
