package ru.itq.docs.backend.service;

import ru.itq.docs.backend.dto.HistoryDto;
import ru.itq.docs.backend.dto.HistorySaveRequest;

import java.util.List;
import java.util.Map;

public interface HistoryService {
    void saveHistory(HistorySaveRequest request);

    List<HistoryDto> getHistory(Long documentId);

    /**
     * Получить историю для списка документов
     * @param documentsIds список идентификаторов документов
     * @return {@code Map<Long, List<HistoryDto>} ключ - id документа,
     * значение - список записей истории HistoryDto для конкретного документа
     */
    Map<Long, List<HistoryDto>> getHistory(List<Long> documentsIds);
}
