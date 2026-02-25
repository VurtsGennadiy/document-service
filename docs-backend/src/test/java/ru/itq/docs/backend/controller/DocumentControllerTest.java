package ru.itq.docs.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.dto.DocumentUpdateStatusRequest;
import ru.itq.docs.backend.dto.DocumentWithHistoryDto;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.entity.DocumentApproveStatus;
import ru.itq.docs.backend.entity.DocumentStatus;
import ru.itq.docs.backend.entity.DocumentSubmitStatus;
import ru.itq.docs.backend.exception.ItemNotFoundException;
import ru.itq.docs.backend.service.DocumentService;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
public class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DocumentService documentService;

    private List<DocumentDto> documentDtos = new ArrayList<>();

    @BeforeEach
    void setTestData() {
        DocumentDto dto1 = new DocumentDto();
        dto1.setId(1L);
        dto1.setAuthor("tester");
        dto1.setName("test_doc");
        dto1.setNumber(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_0001");
        dto1.setStatus(DocumentStatus.DRAFT);
        dto1.setCreated(ZonedDateTime.now());
        dto1.setUpdated(ZonedDateTime.now());
        documentDtos.add(dto1);

        DocumentDto dto2 = new DocumentDto();
        dto1.setId(2L);
        dto1.setAuthor("tester");
        dto1.setName("test_doc");
        dto1.setNumber(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_0002");
        dto1.setStatus(DocumentStatus.DRAFT);
        dto1.setCreated(ZonedDateTime.now());
        dto1.setUpdated(ZonedDateTime.now());
        documentDtos.add(dto2);
    }

    private DocumentWithHistoryDto getDocumentWithHistory() {
        DocumentWithHistoryDto dto = new DocumentWithHistoryDto();
        dto.setId(1L);
        dto.setAuthor("tester");
        dto.setName("test_doc");
        dto.setNumber(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_0001");
        dto.setStatus(DocumentStatus.DRAFT);
        dto.setCreated(ZonedDateTime.now());
        dto.setUpdated(ZonedDateTime.now());
        dto.setHistory(List.of());
        return dto;
    }

    @Test
    @SneakyThrows
    void getDocumentById_whenFound_thenStatusOkAndReturnDocumentDto() {
        Long documentId = 1L;
        DocumentWithHistoryDto expected = getDocumentWithHistory();
        when(documentService.getDocument(documentId)).thenReturn(expected);

        String response = mockMvc.perform(get("/document/{documentId}", documentId))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }

    @Test
    @SneakyThrows
    void getDocumentById_whenNotFound_thenStatus404AndReturnErrorResponse() {
        Long documentId = 1L;
        String errorMessage = "Документ id = " + documentId + " не существует";
        doThrow(new ItemNotFoundException(errorMessage))
                .when(documentService).getDocument(documentId);

        mockMvc.perform(get("/document/{documentId}", documentId))
                .andExpectAll(
                        status().isNotFound(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.status").value(404),
                        jsonPath("$.message").value(errorMessage));
    }

    @Test
    @SneakyThrows
    void createDocuments_whenRequestValid_thenStatus201AndReturnDocumentDto() {
        DocumentDto expected = documentDtos.getFirst();
        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setName("document_create_test");
        String author = "tester";

        when(documentService.createDocument(request, author)).thenReturn(expected);

        String response = mockMvc.perform(post("/document")
                        .content(objectMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Username", author))
                .andExpectAll(
                        status().isCreated(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }

    @Test
    @SneakyThrows
    @DisplayName("Создание документа. Ошибка валидации @Valid")
    void createDocument_whenNotValidException_thenStatus400AndReturnErrorResponse() {
        mockMvc.perform(post("/document")
                        .content(objectMapper.writeValueAsString(new DocumentCreateRequest()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Username", "tester"))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.status").value(400),
                        jsonPath("$.message", containsString("Поле name")));
    }

    @Test
    @SneakyThrows
    @DisplayName("Создание документа. Ошибка валидации @Validation")
    void createDocument_whenNotValidationException_thenStatus400AndReturnErrorResponse() {
        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setName("test_doc");

        mockMvc.perform(post("/document")
                        .content(objectMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Username", " "))
                .andExpectAll(
                        status().isBadRequest(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.status").value(400),
                        jsonPath("$.message", containsString("username")));
    }

    @Test
    @SneakyThrows
    void createDocument_whenNumberUniqueViolation_thenStatus409AndReturnErrorResponse() {
        DocumentCreateRequest request = new DocumentCreateRequest();
        request.setName("document_create_test");
        String author = "tester";
        String errorMessage = "Документ с указанным номером уже существует";
        doThrow(new DataIntegrityViolationException("documents_number_key"))
                .when(documentService).createDocument(request, author);

        mockMvc.perform(post("/document")
                        .content(objectMapper.writeValueAsString(request))
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Username", author))
                .andExpectAll(
                        status().isConflict(),
                        content().contentType(MediaType.APPLICATION_JSON),
                        jsonPath("$.status").value(409),
                        jsonPath("$.message").value(errorMessage));
    }

    @Test
    @SneakyThrows
    void getDocumentsById_whenFound_thenReturnListDto() {
        List<DocumentDto> expected = documentDtos;
        when(documentService.getDocuments(any())).thenReturn(expected);

        String response = mockMvc.perform(get("/document")
                        .param("ids", "1", "2"))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }

    @Test
    @SneakyThrows
    void findDocuments_whenFound_thenReturnListDto() {
        List<DocumentDto> expected = documentDtos;
        when(documentService.findDocuments(any())).thenReturn(expected);

        String response = mockMvc.perform(get("/document/search"))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }

    @Test
    @SneakyThrows
    void submitDocuments_whenRequestValid_thenReturnMapSubmitStatus() {
        Map<Long, DocumentSubmitStatus> expected = new HashMap<>();
        expected.put(1L, DocumentSubmitStatus.SUCCESS);
        expected.put(2L, DocumentSubmitStatus.CONFLICT);

        DocumentUpdateStatusRequest request = new DocumentUpdateStatusRequest();
        request.setDocumentsIds(Set.of(1L, 2L));

        when(documentService.submitDocuments(any(), any())).thenReturn(expected);

        String response = mockMvc.perform(patch("/document/submit")
                        .header("X-Username", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }

    @Test
    @SneakyThrows
    void approveDocuments_whenRequestValid_thenReturnMapApproveStatus() {
        Map<Long, DocumentApproveStatus> expected = new HashMap<>();
        expected.put(1L, DocumentApproveStatus.CONFLICT);
        expected.put(2L, DocumentApproveStatus.SUCCESS);

        DocumentUpdateStatusRequest request = new DocumentUpdateStatusRequest();
        request.setDocumentsIds(Set.of(1L, 2L));

        when(documentService.approveDocuments(any(), any())).thenReturn(expected);

        String response = mockMvc.perform(patch("/document/approve")
                        .header("X-Username", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpectAll(
                        status().isOk(),
                        content().contentType(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();

        assertEquals(objectMapper.writeValueAsString(expected), response);
    }
}
