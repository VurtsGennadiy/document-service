package ru.itq.docs.backend.service;

import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;

public interface DocumentService {
    DocumentDto createDocument(DocumentCreateRequest request);
}
