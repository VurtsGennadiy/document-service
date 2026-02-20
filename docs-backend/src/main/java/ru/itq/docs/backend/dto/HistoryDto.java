package ru.itq.docs.backend.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.itq.docs.backend.entity.DocumentAction;

import java.time.ZonedDateTime;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HistoryDto {
    Long documentId;
    DocumentAction action;
    String initiator;
    String comment;
    ZonedDateTime changed;
}
