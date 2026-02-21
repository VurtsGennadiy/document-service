package ru.itq.docs.backend.service;

import ru.itq.docs.backend.dto.*;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;

import java.util.List;
import java.util.Map;

public interface DocumentService {
    DocumentDto createDocument(DocumentCreateRequest request, String username);

    Map<Long, DocumentSubmitStatus> submitDocuments(DocumentUpdateStatusRequest request, String username);

    Map<Long, DocumentApproveStatus> approveDocuments(DocumentUpdateStatusRequest request, String username);

    DocumentWithHistoryDto getDocument(Long documentId);

    List<DocumentDto> getDocuments(DocumentSearchParam param);

    List<DocumentDto> findDocuments(DocumentSearchParam param);
}
