package com.blockhire.backend.service;

import com.blockhire.backend.blockchain.contract.BlockHire;
import com.blockhire.backend.dto.*;
import com.blockhire.backend.entity.BlockchainRecord;
import com.blockhire.backend.entity.JobApplication;
import com.blockhire.backend.entity.RecruitmentEvent;
import com.blockhire.backend.entity.Student;
import com.blockhire.backend.entity.enums.DocumentType;
import com.blockhire.backend.exception.ApiException;
import com.blockhire.backend.repository.BlockchainRecordRepository;
import com.blockhire.backend.repository.JobApplicationRepository;
import com.blockhire.backend.repository.RecruitmentEventRepository;
import com.blockhire.backend.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * IMPORTANT: BlockHire the contract bean only exists when
 * app.blockchain.enabled=true (see Web3jConfig, which is
 * @ConditionalOnProperty on that same flag). Since the documented
 * default is app.blockchain.enabled=false, this service accepts
 * Optional<BlockHire> rather than BlockHire directly — otherwise Spring
 * fails to construct this bean at startup ("no qualifying bean of type
 * BlockHire"), which would prevent the entire application from booting
 * whenever blockchain integration is disabled.
 *
 * Every method that actually needs to call the contract checks for its
 * presence first and returns a clear 503 if it's absent, rather than
 * crashing the app or silently pretending to succeed. getEvents() never
 * touches the contract (it only reads the MySQL mirror table), so it
 * works identically regardless of whether blockchain is enabled.
 */
@Service
public class BlockchainService {

    private final Optional<BlockHire> contract;
    private final StudentRepository studentRepository;
    private final JobApplicationRepository applicationRepository;
    private final BlockchainRecordRepository blockchainRecordRepository;
    private final RecruitmentEventRepository recruitmentEventRepository;

    public BlockchainService(Optional<BlockHire> contract,
                             StudentRepository studentRepository,
                             JobApplicationRepository applicationRepository,
                             BlockchainRecordRepository blockchainRecordRepository,
                             RecruitmentEventRepository recruitmentEventRepository) {
        this.contract = contract;
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
        this.blockchainRecordRepository = blockchainRecordRepository;
        this.recruitmentEventRepository = recruitmentEventRepository;
    }

    private BlockHire requireContract() {
        return contract.orElseThrow(() -> new ApiException(
                "Blockchain integration is disabled on this server (app.blockchain.enabled=false). "
                        + "Deploy BlockHire.sol to a running Ganache instance and set app.blockchain.enabled=true, "
                        + "app.blockchain.rpc-url, app.blockchain.private-key and app.blockchain.contract-address "
                        + "in application.properties to use this feature.",
                HttpStatus.SERVICE_UNAVAILABLE));
    }

    @Transactional
    public BlockchainRecordDTO recordDocument(BlockchainDocumentRequest request) {
        BlockHire chain = requireContract();

        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ApiException("Student not found", HttpStatus.NOT_FOUND));

        DocumentType type = parseDocumentType(request.getDocumentType());

        TransactionReceipt receipt;
        try {
            receipt = chain.recordDocumentHash(
                    BigInteger.valueOf(student.getId()),
                    type.name(),
                    request.getDocumentHash(),
                    request.getIpfsCid() == null ? "" : request.getIpfsCid()
            ).send();
        } catch (Exception e) {
            throw new ApiException("Blockchain transaction failed: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }

        BlockchainRecord record = new BlockchainRecord();
        record.setStudent(student);
        record.setDocumentType(type);
        record.setDocumentHash(request.getDocumentHash());
        record.setIpfsCid(request.getIpfsCid());
        record.setTransactionHash(receipt.getTransactionHash());
        record.setBlockNumber(receipt.getBlockNumber() == null ? null : receipt.getBlockNumber().longValue());

        BlockchainRecord saved = blockchainRecordRepository.save(record);
        return new BlockchainRecordDTO(saved);
    }

    @Transactional(readOnly = true)
    public DocumentVerifyResponse verifyDocument(Long studentId, String documentTypeRaw, String documentHash) {
        BlockHire chain = requireContract();
        DocumentType type = parseDocumentType(documentTypeRaw);

        boolean verified;
        try {
            verified = chain.verifyDocument(BigInteger.valueOf(studentId), type.name(), documentHash).send();
        } catch (Exception e) {
            throw new ApiException("Blockchain verification call failed: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }

        return new DocumentVerifyResponse(verified, studentId, type, documentHash);
    }

    @Transactional
    public RecruitmentEventDTO recordEvent(RecruitmentEventRequest request) {
        BlockHire chain = requireContract();

        JobApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        TransactionReceipt receipt;
        try {
            receipt = chain.recordRecruitmentEvent(
                    BigInteger.valueOf(application.getId()),
                    request.getEventType(),
                    request.getEventData() == null ? "" : request.getEventData()
            ).send();
        } catch (Exception e) {
            throw new ApiException("Blockchain transaction failed: " + e.getMessage(), HttpStatus.SERVICE_UNAVAILABLE);
        }

        RecruitmentEvent event = new RecruitmentEvent();
        event.setApplication(application);
        event.setEventType(request.getEventType());
        event.setEventData(request.getEventData());
        event.setTransactionHash(receipt.getTransactionHash());

        RecruitmentEvent saved = recruitmentEventRepository.save(event);
        return new RecruitmentEventDTO(saved);
    }

    /**
     * Reads only from the MySQL mirror table — never touches the
     * contract — so this works identically whether or not blockchain
     * integration is enabled.
     */
    @Transactional(readOnly = true)
    public List<RecruitmentEventDTO> getEvents(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApiException("Application not found", HttpStatus.NOT_FOUND);
        }
        return recruitmentEventRepository.findByApplicationId(applicationId).stream()
                .map(RecruitmentEventDTO::new)
                .collect(Collectors.toList());
    }

    private DocumentType parseDocumentType(String raw) {
        try {
            return DocumentType.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException("Invalid documentType. Must be RESUME or CERTIFICATE", HttpStatus.BAD_REQUEST);
        }
    }
}