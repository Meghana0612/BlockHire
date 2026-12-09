package com.blockhire.backend.repository;

import com.blockhire.backend.entity.BlockchainRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BlockchainRecordRepository extends JpaRepository<BlockchainRecord, Long> {
    List<BlockchainRecord> findByStudentId(Long studentId);
    List<BlockchainRecord> findByDocumentId(Long documentId);
}