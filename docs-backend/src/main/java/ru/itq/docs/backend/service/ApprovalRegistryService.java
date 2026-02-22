package ru.itq.docs.backend.service;


import ru.itq.docs.backend.dto.RegistryEntryDto;

import java.util.List;

public interface ApprovalRegistryService {
    void save(Long documentsId);

    List<RegistryEntryDto> findAllByDocumentId(Long documentId);

    void deleteAllByDocumentsIds(List<Long> documentIds);
}
