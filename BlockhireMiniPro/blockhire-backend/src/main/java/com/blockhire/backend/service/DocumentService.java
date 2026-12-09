package com.blockhire.backend.service;

import com.blockhire.backend.blockchain.BlockchainRecorderService;
import com.blockhire.backend.blockchain.BlockchainTxResult;
import com.blockhire.backend.dto.DocumentDTO;
import com.blockhire.backend.entity.BlockchainRecord;
import com.blockhire.backend.entity.Document;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.enums.DocumentType;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.BlockchainRecordRepository;
import com.blockhire.backend.repository.DocumentRepository;
import com.blockhire.backend.repository.StudentRepository;
import com.blockhire.backend.storage.DocumentStorageService;
import com.blockhire.backend.storage.StorageResult;
import com.blockhire.backend.util.FileHashUtil;
import com.blockhire.backend.util.PdfValidationUtil;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Service
public class DocumentService {

    private final StudentRepository studentRepository;
    private final DocumentRepository documentRepository;
    private final BlockchainRecordRepository blockchainRecordRepository;
    private final DocumentStorageService storageService;
    private final BlockchainRecorderService blockchainRecorderService;

    public DocumentService(StudentRepository studentRepository,
                           DocumentRepository documentRepository,
                           BlockchainRecordRepository blockchainRecordRepository,
                           DocumentStorageService storageService,
                           BlockchainRecorderService blockchainRecorderService) {
        this.studentRepository = studentRepository;
        this.documentRepository = documentRepository;
        this.blockchainRecordRepository = blockchainRecordRepository;
        this.storageService = storageService;
        this.blockchainRecorderService = blockchainRecorderService;
    }

    @Transactional
    public DocumentDTO upload(Long studentId, DocumentType documentType, MultipartFile file) {

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ApiException("Student not found with id: " + studentId, HttpStatus.NOT_FOUND));

        PdfValidationUtil.validate(file);

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new ApiException("Failed to read uploaded file", HttpStatus.BAD_REQUEST);
        }

        String hash = FileHashUtil.sha256Hex(content);

        StorageResult storageResult;
        try {
            storageResult = storageService.store(content, file.getOriginalFilename());
        } catch (IOException e) {
            throw new ApiException("Failed to store uploaded file: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }

        Document document = new Document();
        document.setStudent(student);
        document.setDocumentType(documentType);
        document.setFileName(file.getOriginalFilename());
        document.setStoragePath(storageResult.getReference());
        document.setIpfsCid(storageResult.getIpfsCid());
        document.setFileHash(hash);
        document = documentRepository.save(document);

        Optional<BlockchainTxResult> txResult = blockchainRecorderService.recordDocumentHash(
                studentId, documentType, hash, storageResult.getIpfsCid());

        String status = "UPLOADED";

        if (txResult.isPresent()) {
            BlockchainTxResult tx = txResult.get();
            document.setBlockchainTxHash(tx.getTransactionHash());
            document = documentRepository.save(document);

            BlockchainRecord record = new BlockchainRecord();
            record.setStudent(student);
            record.setDocument(document);
            record.setDocumentType(documentType);
            record.setDocumentHash(hash);
            record.setIpfsCid(storageResult.getIpfsCid());
            record.setTransactionHash(tx.getTransactionHash());
            record.setBlockNumber(tx.getBlockNumber());
            blockchainRecordRepository.save(record);

            status = "BLOCKCHAIN_VERIFIED";
        }

        if (documentType == DocumentType.RESUME) {
            student.setResumeStatus(status);
        } else {
            student.setCertificateStatus(status);
        }
        studentRepository.save(student);

        return new DocumentDTO(document);
    }

    @Transactional(readOnly = true)
    public DocumentDTO getLatest(Long studentId, DocumentType documentType) {
        Document document = documentRepository
                .findTopByStudentIdAndDocumentTypeOrderByUploadedAtDesc(studentId, documentType)
                .orElseThrow(() -> new ApiException(
                        "No " + documentType.name().toLowerCase() + " uploaded yet for this student",
                        HttpStatus.NOT_FOUND));
        return new DocumentDTO(document);
    }

    @Transactional(readOnly = true)
    public byte[] getLatestFileBytes(Long studentId, DocumentType documentType) {
        Document document = documentRepository
                .findTopByStudentIdAndDocumentTypeOrderByUploadedAtDesc(studentId, documentType)
                .orElseThrow(() -> new ApiException(
                        "No " + documentType.name().toLowerCase() + " uploaded yet for this student",
                        HttpStatus.NOT_FOUND));

        // Defensive guard: a Document row should always have a storagePath
        // set by upload() above, but if one is ever missing (corrupted row,
        // future data migration gap), fail with a clear 404 rather than
        // letting Paths.get(null) throw an unchecked NullPointerException
        // that would otherwise surface as an opaque "Unexpected server
        // error: null" via GlobalExceptionHandler's generic catch-all.
        if (document.getStoragePath() == null || document.getStoragePath().isBlank()) {
            throw new ApiException(
                    "This document's file is not available for download (no storage reference on record). "
                            + "The metadata exists but the underlying file location was never recorded.",
                    HttpStatus.NOT_FOUND);
        }

        try {
            return storageService.retrieve(document.getStoragePath());
        } catch (IOException e) {
            throw new ApiException("Failed to retrieve stored file: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}