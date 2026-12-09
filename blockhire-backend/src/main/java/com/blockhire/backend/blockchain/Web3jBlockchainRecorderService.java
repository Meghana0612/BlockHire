package com.blockhire.backend.blockchain;

import com.blockhire.backend.blockchain.contract.BlockHire;
import com.blockhire.backend.entity.enums.DocumentType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.math.BigInteger;
import java.util.Optional;

/**
 * Active when app.blockchain.enabled=true. Sends a REAL transaction to
 * the deployed BlockHire.sol contract on Ganache and returns the
 * genuinely mined transaction hash. If the chain call fails (Ganache
 * not running, out of gas, etc.), returns empty rather than fabricating
 * a result — the document upload still succeeds, just without
 * blockchain verification.
 */
@Service
@ConditionalOnProperty(name = "app.blockchain.enabled", havingValue = "true")
public class Web3jBlockchainRecorderService implements BlockchainRecorderService {

    private static final Logger log = LoggerFactory.getLogger(Web3jBlockchainRecorderService.class);

    private final BlockHire contract;

    public Web3jBlockchainRecorderService(BlockHire contract) {
        this.contract = contract;

        log.info("==============================================");
        log.info("BLOCKCHAIN SERVICE ENABLED");
        log.info("Contract address: {}", contract.getContractAddress());
        log.info("==============================================");
    }

    @Override
    public Optional<BlockchainTxResult> recordDocumentHash(Long studentId,
                                                           DocumentType documentType,
                                                           String documentHash,
                                                           String ipfsCid) {
        try {
            TransactionReceipt receipt = contract.recordDocumentHash(
                    BigInteger.valueOf(studentId),
                    documentType.name(),
                    documentHash,
                    ipfsCid == null ? "" : ipfsCid
            ).send();

            Long blockNumber = receipt.getBlockNumber() == null ? null : receipt.getBlockNumber().longValue();
            return Optional.of(new BlockchainTxResult(receipt.getTransactionHash(), blockNumber));

        } catch (Exception e) {
            log.error("Blockchain document recording failed for studentId={}: {}", studentId, e.getMessage(), e);
            return Optional.empty();
        }
    }
}