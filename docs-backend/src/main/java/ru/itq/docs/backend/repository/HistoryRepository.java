package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itq.docs.backend.entity.HistoryEntry;

import java.util.List;

public interface HistoryRepository extends JpaRepository<HistoryEntry, Long> {
    List<HistoryEntry> findByDocumentId(Long documentId);

    int countByDocumentId(Long documentId);

    List<HistoryEntry> findByDocumentIdIn(List<Long> documentsIds);

    int deleteAllByDocumentIdIn(List<Long> documentsIds);
}
