package ru.itq.docs.backend.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.time.ZonedDateTime;

@Entity
@Table(name = "history")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class HistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    Long id;

    @Column(name = "document_id", nullable = false)
    Long documentId;

    @Column(name = "initiator", nullable = false)
    String initiator;

    @Enumerated(EnumType.STRING)
    @Column(name = "action")
    DocumentAction action;

    @Column(name = "comment")
    String comment;

    @Column(name = "changed_at", nullable = false)
    ZonedDateTime changed;
}
