package ru.itq.docs.backend.util.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ru.itq.docs.backend.dto.RegistryEntryDto;
import ru.itq.docs.backend.entity.RegistryEntry;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RegistryMapper {

    List<RegistryEntryDto> toDto(List<RegistryEntry> entriesList);
}
