package ru.itq.docs.backend.util.mapper;

import org.mapstruct.*;
import ru.itq.docs.backend.dto.DocumentCreateRequest;
import ru.itq.docs.backend.dto.DocumentDto;
import ru.itq.docs.backend.dto.DocumentWithHistoryDto;
import ru.itq.docs.backend.dto.HistoryDto;
import ru.itq.docs.backend.entity.Document;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface DocumentMapper {
    DocumentDto toDto(Document document);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    Document toDocument(DocumentCreateRequest request, String author);

    DocumentWithHistoryDto documentWithHistory(Document document, List<HistoryDto> history);
}
