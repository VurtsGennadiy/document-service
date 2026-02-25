package ru.itq.docs.backend.integration;

import lombok.RequiredArgsConstructor;
import org.hibernate.annotations.processing.SQL;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.repository.HistoryRepository;
import ru.itq.docs.backend.repository.RegistryRepository;
import ru.itq.docs.backend.service.DocumentServiceImpl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("integrationTest")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Sql(scripts = "/create-documents.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
public class DocumentServiceIT {

    private final DocumentServiceImpl documentService;
    private final DocumentRepository documentRepository;
    private final RegistryRepository registryRepository;
    private final HistoryRepository historyRepository;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18");

    @DisplayName("Создание документа")
    @Test
    @Sql(statements = "update doc_number_counter set current_value = 5554 where id = 1")
    void createDocument_documentSaved() {
        String username = "tester";
        String documentName = "Integration test document";
        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setName(documentName);
        String expectedDocNumber = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_5555";

        DocumentDto dto = documentService.createDocument(request, username);
        Optional<Document> entityOptional = documentRepository.findById(dto.getId());

        assertTrue(entityOptional.isPresent());
        Document document = entityOptional.get();

        assertEquals(username, dto.getAuthor());
        assertEquals(documentName, dto.getName());
        assertEquals(expectedDocNumber, dto.getNumber());

        assertEquals(username, document.getAuthor());
        assertEquals(documentName, document.getName());
        assertEquals(expectedDocNumber, document.getNumber());
    }

    @Test
    @DisplayName("Пакетное согласование документов")
    void submitDocuments() {
        Map<Long, DocumentSubmitStatus> expected = new HashMap<>();
        expected.put(1000L, DocumentSubmitStatus.NOT_FOUND);
        expected.put(1001L, DocumentSubmitStatus.SUCCESS);
        expected.put(1002L, DocumentSubmitStatus.SUCCESS);
        expected.put(1005L, DocumentSubmitStatus.CONFLICT);
        expected.put(1006L, DocumentSubmitStatus.CONFLICT);
        expected.put(1007L, DocumentSubmitStatus.CONFLICT);
        expected.put(1008L, DocumentSubmitStatus.CONFLICT);

        String username = "tester";
        String comment = "batch_submit_document_test";
        DocumentUpdateStatusRequest updateStatusRequest = new DocumentUpdateStatusRequest();
        updateStatusRequest.setComment(comment);
        updateStatusRequest.setDocumentsIds(expected.keySet());

        Map<Long, DocumentSubmitStatus> result = documentService.submitDocuments(updateStatusRequest, username);
        assertEquals(expected, result);

        List<Document> entities = documentRepository.findAllById(expected.keySet());
        Map<Long, Document> entitesMap = entities.stream()
                .collect(Collectors.toMap(Document::getId, Function.identity()));

        assertEquals(DocumentStatus.SUBMITTED, entitesMap.get(1001L).getStatus());
        assertEquals(DocumentStatus.SUBMITTED, entitesMap.get(1002L).getStatus());
        assertEquals(DocumentStatus.SUBMITTED, entitesMap.get(1005L).getStatus());
        assertEquals(DocumentStatus.SUBMITTED, entitesMap.get(1006L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1007L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1008L).getStatus());

        assertEquals(1, historyRepository.countByDocumentId(1001L));
        assertEquals(1, historyRepository.countByDocumentId(1002L));
        assertEquals(0, historyRepository.countByDocumentId(1005L));
        assertEquals(0, historyRepository.countByDocumentId(1006L));
        assertEquals(0, historyRepository.countByDocumentId(1007L));
        assertEquals(0, historyRepository.countByDocumentId(1008L));
    }

    @Test
    @DisplayName("Пакетное утверждение документов. Сохранение в регистр.")
    void approveDocuments_registrySaved() {
        Map<Long, DocumentApproveStatus> expected = new HashMap<>();
        expected.put(1000L, DocumentApproveStatus.NOT_FOUND);
        expected.put(1003L, DocumentApproveStatus.CONFLICT);
        expected.put(1004L, DocumentApproveStatus.CONFLICT);
        expected.put(1005L, DocumentApproveStatus.SUCCESS);
        expected.put(1006L, DocumentApproveStatus.SUCCESS);
        expected.put(1007L, DocumentApproveStatus.CONFLICT);
        expected.put(1008L, DocumentApproveStatus.CONFLICT);

        String username = "tester";
        String comment = "batch_approve_document_test";
        DocumentUpdateStatusRequest updateStatusRequest = new DocumentUpdateStatusRequest();
        updateStatusRequest.setComment(comment);
        updateStatusRequest.setDocumentsIds(expected.keySet());

        Map<Long, DocumentApproveStatus> result = documentService.approveDocuments(updateStatusRequest, username);
        assertEquals(expected, result);

        Map<Long, Document> entitesMap = documentRepository.findAllById(expected.keySet())
                .stream().collect(Collectors.toMap(Document::getId, Function.identity()));

        assertEquals(DocumentStatus.DRAFT, entitesMap.get(1003L).getStatus());
        assertEquals(DocumentStatus.DRAFT, entitesMap.get(1004L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1005L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1006L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1007L).getStatus());
        assertEquals(DocumentStatus.APPROVED, entitesMap.get(1008L).getStatus());

        assertEquals(0, registryRepository.countByDocumentId(1003L));
        assertEquals(0, registryRepository.countByDocumentId(1004L));
        assertEquals(1, registryRepository.countByDocumentId(1005L));
        assertEquals(1, registryRepository.countByDocumentId(1006L));
        assertEquals(0, registryRepository.countByDocumentId(1007L));
        assertEquals(0, registryRepository.countByDocumentId(1008L));

        assertEquals(0, historyRepository.countByDocumentId(1003L));
        assertEquals(0, historyRepository.countByDocumentId(1004L));
        assertEquals(1, historyRepository.countByDocumentId(1005L));
        assertEquals(1, historyRepository.countByDocumentId(1006L));
        assertEquals(0, historyRepository.countByDocumentId(1007L));
        assertEquals(0, historyRepository.countByDocumentId(1008L));
    }
}
