package com.blockhire.backend.repository;

import com.blockhire.backend.entity.Document;
import com.blockhire.backend.entity.enums.DocumentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByStudentId(Long studentId);
    Optional<Document> findTopByStudentIdAndDocumentTypeOrderByUploadedAtDesc(Long studentId, DocumentType documentType);
}