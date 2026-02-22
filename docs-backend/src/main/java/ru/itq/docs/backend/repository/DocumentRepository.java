package ru.itq.docs.backend.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import ru.itq.docs.backend.entity.Document;
import ru.itq.docs.backend.entity.DocumentStatusView;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<DocumentStatusView> findByIdIn(List<Long> ids);

    @Modifying
    @NativeQuery("""
            UPDATE documents
            SET status = :status
            WHERE id IN :ids
            RETURNING id""")
    List<Long> updateStatus(@Param("ids") List<Long> ids, @Param("status") String status);

    @Modifying
    @NativeQuery("""
            UPDATE documents
            SET status = :status
            WHERE id = :id""")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int deleteAllByIdIn(List<Long> documentsIds);

    Page<Document> findByIdIn(List<Long> ids, Pageable pageable);

    Page<Document> findAll(Specification<Document> specification, Pageable pageable);

    List<Document> findAllByNameIs(String name);
}
