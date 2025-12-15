package com.offket.aiservice.repository;

import com.offket.aiservice.model.DocumentTemplate;
import com.offket.aiservice.model.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentTemplateRepository extends JpaRepository<DocumentTemplate, Long> {

    Page<DocumentTemplate> findByDocumentType(DocumentType documentType, Pageable pageable);

    Page<DocumentTemplate> findByOrganizationId(Long organizationId, Pageable pageable);

    List<DocumentTemplate> findByDocumentTypeAndIsActiveTrue(DocumentType documentType);

    Optional<DocumentTemplate> findByDocumentTypeAndIsDefaultTrue(DocumentType documentType);

    Optional<DocumentTemplate> findByOrganizationIdAndDocumentTypeAndIsDefaultTrue(Long organizationId, DocumentType documentType);
}

