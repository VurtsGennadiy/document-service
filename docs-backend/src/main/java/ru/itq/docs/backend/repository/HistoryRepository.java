package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.itq.docs.backend.entity.HistoryEntry;

import java.util.List;

public interface HistoryRepository extends JpaRepository<HistoryEntry, Long> {


}
