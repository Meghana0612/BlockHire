package com.blockhire.backend.blockchain;

/** Result of a successful on-chain write: the real mined transaction hash. */
public class BlockchainTxResult {

    private final String transactionHash;
    private final Long blockNumber;

    public BlockchainTxResult(String transactionHash, Long blockNumber) {
        this.transactionHash = transactionHash;
        this.blockNumber = blockNumber;
    }

    public String getTransactionHash() {
        return transactionHash;
    }

    public Long getBlockNumber() {
        return blockNumber;
    }
}