package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itq.docs.backend.entity.HistoryEntry;

public interface HistoryRepository extends JpaRepository<HistoryEntry, Long> {
}
