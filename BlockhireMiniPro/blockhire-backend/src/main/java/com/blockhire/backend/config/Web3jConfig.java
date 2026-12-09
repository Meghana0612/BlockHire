package com.blockhire.backend.config;

import com.blockhire.backend.blockchain.contract.BlockHire;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.ContractGasProvider;
import org.web3j.tx.gas.StaticGasProvider;

import java.math.BigInteger;

/**
 * All beans here are created ONLY when app.blockchain.enabled=true —
 * otherwise app.blockchain.private-key is a placeholder string that
 * would fail Credentials.create() at startup. When disabled,
 * NoOpBlockchainRecorderService needs none of these beans at all.
 */
@Configuration
@ConditionalOnProperty(name = "app.blockchain.enabled", havingValue = "true")
public class Web3jConfig {

    @Value("${app.blockchain.rpc-url}")
    private String rpcUrl;

    @Value("${app.blockchain.private-key}")
    private String privateKey;

    @Value("${app.blockchain.contract-address}")
    private String contractAddress;

    @Value("${app.blockchain.gas-price}")
    private BigInteger gasPrice;

    @Value("${app.blockchain.gas-limit}")
    private BigInteger gasLimit;

    @Bean
    public Web3j web3j() {
        return Web3j.build(new HttpService(rpcUrl));
    }

    @Bean
    public Credentials credentials() {
        return Credentials.create(privateKey);
    }

    @Bean
    public ContractGasProvider gasProvider() {
        return new StaticGasProvider(gasPrice, gasLimit);
    }

    @Bean
    public BlockHire blockHireContract(Web3j web3j, Credentials credentials, ContractGasProvider gasProvider) {
        return BlockHire.load(contractAddress, web3j, credentials, gasProvider);
    }
}