package ru.itq.docs.backend.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

import java.time.ZonedDateTime;

@Entity
@Table(name = "history")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "history_id_seq")
    @SequenceGenerator(name = "history_id_seq", sequenceName = "history_id_seq", allocationSize = 50)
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

    @CreationTimestamp(source = SourceType.VM)
    @Column(name = "changed_at", nullable = false)
    ZonedDateTime changed;
}
