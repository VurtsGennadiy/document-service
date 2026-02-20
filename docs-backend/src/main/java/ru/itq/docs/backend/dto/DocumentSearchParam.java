package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.cglib.core.Local;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import ru.itq.docs.backend.entity.DocumentStatus;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Параметры для поиска документов.
 * Поддерживается фильтрация, сортировка и пагинация.
 * Поддерживается фильтрация по статусу, автору и периоду создания документа.
 * Поля документа по которым возможна сортировка определены в перечислении {@link SortField}
 */
@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentSearchParam {
    @Builder.Default
    List<Long> ids = new ArrayList<>();

    @Builder.Default
    SortField sortField = SortField.CREATED;

    @Builder.Default
    Boolean ascending = true;

    @Builder.Default
    Integer from = 0;

    @Builder.Default
    Integer size = 20;

    DocumentStatus status;

    String author;

    LocalDateTime createdFrom;

    LocalDateTime createdTo;

    public Pageable getPageable() {
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, sortField.getEntityField());
        return PageRequest.of(from / size, size, sort);
    }
}

