package ru.itq.docs.backend.integration;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.repository.HistoryRepository;
import ru.itq.docs.backend.service.ApprovalRegistryService;
import ru.itq.docs.backend.service.DocumentServiceImpl;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("integrationTest")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@Sql(scripts = "/rollback-approval-test.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DocumentServiceRollbackApproveIT {

    private final DocumentServiceImpl documentService;
    private final DocumentRepository documentRepository;
    private final HistoryRepository historyRepository;

    @MockitoBean
    private ApprovalRegistryService registryService;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18");

    @Test
    @DisplayName("Пакетное утверждение документов. Откат approve при ошибке записи в регистр")
    void approveDocuments_rollbackApprove() {
        doThrow(new RuntimeException()).when(registryService).save(eq(2009L));

        Map<Long, DocumentApproveStatus> expected = new HashMap<>();
        expected.put(2009L, DocumentApproveStatus.REGISTRY_ERROR);
        expected.put(2010L, DocumentApproveStatus.SUCCESS);

        String username = "tester";
        String comment = "batch_approve_rollback_test";
        DocumentUpdateStatusRequest updateStatusRequest = new DocumentUpdateStatusRequest();
        updateStatusRequest.setComment(comment);
        updateStatusRequest.setDocumentsIds(expected.keySet());

        Map<Long, DocumentApproveStatus> result = documentService.approveDocuments(updateStatusRequest, username);
        assertEquals(expected, result);

        assertEquals(DocumentStatus.SUBMITTED, documentRepository.findById(2009L).get().getStatus());
        assertEquals(DocumentStatus.APPROVED, documentRepository.findById(2010L).get().getStatus());

        verify(registryService, times(1)).save(2009L);
        verify(registryService, times(1)).save(2010L);

        assertEquals(0, historyRepository.countByDocumentId(2009L));
        assertEquals(1, historyRepository.countByDocumentId(2010L));
    }
}
