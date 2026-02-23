package ru.itq.docs.util.dto;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

/**
 * DTO для создания нового документа
 */
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DocumentCreateRequest {

    String number;

    String name;
}
