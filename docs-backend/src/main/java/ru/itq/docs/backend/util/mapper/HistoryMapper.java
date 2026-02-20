package ru.itq.docs.backend.util.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.itq.docs.backend.dto.HistoryDto;
import ru.itq.docs.backend.entity.HistoryEntry;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface HistoryMapper {

    HistoryDto toDto(HistoryEntry entry);

    List<HistoryDto> toDto(List<HistoryEntry> entries);
}
