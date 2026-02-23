package ru.itq.docs.util.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.ZonedDateTime;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentDto {

    String name;

    String number;

    String author;

    DocumentStatus status;

    ZonedDateTime created;

    ZonedDateTime updated;
}
