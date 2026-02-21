package ru.itq.docs.backend.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SourceType;

import java.time.ZonedDateTime;

@Entity
@Table(name = "approval_registry")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@NoArgsConstructor
public class RegistryEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "registry_id_seq")
    @SequenceGenerator(name = "registry_id_seq", sequenceName = "registry_id_seq", allocationSize = 50)
    @Column(name = "id", nullable = false)
    Long id;

    @Column(name = "document_id", nullable = false)
    Long documentId;

    @CreationTimestamp(source = SourceType.VM)
    @Column(name = "created_at", nullable = false)
    ZonedDateTime changed;

    public RegistryEntry(Long documentId) {
        this.documentId = documentId;
    }
}
