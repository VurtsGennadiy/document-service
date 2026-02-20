package ru.itq.docs.backend.service;

import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;

import java.util.Map;

public interface DocumentService {
    DocumentDto createDocument(DocumentCreateRequest request);

    Map<Long, DocumentSubmitStatus> submitDocuments(DocumentUpdateStatusRequest request, String username);
}
