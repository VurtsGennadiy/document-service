package ru.itq.docs.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.repository.DocumentRepository;
import ru.itq.docs.backend.util.mapper.DocumentMapper;

@Service
@Slf4j
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;
    private final DocumentMapper mapper;


    @Override
    @Transactional
    public DocumentDto createDocument(DocumentCreateRequest request) {
        log.debug("Запрос на создание документа: {}", request);

        Document document = mapper.toDocument(request);
        document = repository.save(document);
        DocumentDto dto = mapper.toDto(document);

        log.info("Сохранён новый документ: {}", dto);
        return dto;
    }
}
