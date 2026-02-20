package ru.itq.docs.backend.service;

import ru.itq.docs.backend.dto.HistorySaveRequest;

public interface HistoryService {
    void saveHistory(HistorySaveRequest request);
}
