package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itq.docs.backend.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}
