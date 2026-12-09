package com.blockhire.backend.blockchain;

import com.blockhire.backend.entity.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Active while app.blockchain.enabled=false (default). Does NOT simulate
 * or fake a transaction hash — logs the intent and returns empty, so
 * Document.blockchainTxHash correctly stays null.
 */
@Service
@ConditionalOnProperty(name = "app.blockchain.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpBlockchainRecorderService implements BlockchainRecorderService {

    private static final Logger log = LoggerFactory.getLogger(NoOpBlockchainRecorderService.class);public NoOpBlockchainRecorderService() {
        log.warn("==============================================");
        log.warn("BLOCKCHAIN SERVICE DISABLED - USING NO-OP");
        log.warn("app.blockchain.enabled is being treated as FALSE");
        log.warn("==============================================");
    }


    @Override
    public Optional<BlockchainTxResult> recordDocumentHash(Long studentId,
                                                           DocumentType documentType,
                                                           String documentHash,
                                                           String ipfsCid) {
        log.info("Blockchain recording is disabled (app.blockchain.enabled=false). "
                        + "Would record: studentId={}, type={}, hash={}, ipfsCid={}",
                studentId, documentType, documentHash, ipfsCid);
        return Optional.empty();
    }
}