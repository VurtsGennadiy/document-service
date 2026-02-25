package ru.itq.docs.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.itq.docs.backend.entity.RegistryEntry;

import java.util.List;

public interface RegistryRepository extends JpaRepository<RegistryEntry, Long> {
    List<RegistryEntry> findAllByDocumentId(Long documentId);

    int countByDocumentId(Long documentId);

    int deleteAllByDocumentIdIn(List<Long> documentsIds);
}
