package ru.itq.docs.backend.repository;

import lombok.experimental.UtilityClass;
import org.springframework.data.jpa.domain.Specification;
import ru.itq.docs.backend.dto.DocumentSearchParam;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.entity.DocumentStatus;

import java.time.LocalDateTime;

@UtilityClass
public class DocumentSpecifications {
    public Specification<Document> statusIs(DocumentStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }

    public Specification<Document> authorLike(String author) {
        return (root, query, criteriaBuilder) -> {
            if (author == null || author.isBlank()) {
                return criteriaBuilder.conjunction();
            }
            String searchPattern = author.trim().toLowerCase() + "%";
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("author")), searchPattern);
        };
    }

    public Specification<Document> createdAfter(LocalDateTime dateTimeTo) {
        return (root, query, criteriaBuilder) -> {
            if (dateTimeTo == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.greaterThanOrEqualTo(root.get("created"), dateTimeTo);
        };
    }

    public Specification<Document> createdBefore(LocalDateTime dateTimeFrom) {
        return (root, query, criteriaBuilder) -> {
            if (dateTimeFrom == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.lessThanOrEqualTo(root.get("created"), dateTimeFrom);
        };
    }

    public Specification<Document> documentSearchSpec(DocumentSearchParam param) {
        return statusIs(param.getStatus())
                .and(authorLike(param.getAuthor()))
                .and(createdAfter(param.getCreatedFrom()))
                .and(createdBefore(param.getCreatedTo()));
    }
}
