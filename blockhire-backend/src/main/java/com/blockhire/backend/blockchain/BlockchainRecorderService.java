package com.blockhire.backend.blockchain;

import com.blockhire.backend.entity.enums.DocumentType;

import java.util.Optional;

/**
 * Abstraction over recording a document hash on-chain.
 * NoOpBlockchainRecorderService is active while app.blockchain.enabled=false
 * (honestly returns empty, no fabricated data). Web3jBlockchainRecorderService
 * is active when true, calling the real BlockHire.sol contract via Ganache.
 */
public interface BlockchainRecorderService {

    Optional<BlockchainTxResult> recordDocumentHash(Long studentId,
                                                    DocumentType documentType,
                                                    String documentHash,
                                                    String ipfsCid);
}