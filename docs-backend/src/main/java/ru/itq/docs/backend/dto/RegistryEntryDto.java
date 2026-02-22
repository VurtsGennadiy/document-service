package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.ZonedDateTime;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegistryEntryDto {
    Long id;
    Long documentId;
    ZonedDateTime changed;
}
