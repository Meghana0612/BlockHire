package com.blockhire.backend.blockchain.tools;

import com.blockhire.backend.blockchain.contract.BlockHire;
import org.web3j.crypto.Credentials;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.http.HttpService;
import org.web3j.tx.gas.StaticGasProvider;

import java.math.BigInteger;

/**
 * One-time deployment utility for BlockHire.sol to a local Ganache
 * instance. NOT part of the running Spring Boot application — run this
 * manually once to deploy the contract and obtain its address.
 *
 * Prerequisites: Ganache running, and the Web3j wrapper generated at
 * com.blockhire.backend.blockchain.contract.BlockHire (see deployment
 * instructions, Steps 1-4).
 *
 * Run with:
 *   mvn compile exec:java \
 *     -Dexec.mainClass=com.blockhire.backend.blockchain.tools.DeployContract \
 *     -Dexec.args="http://127.0.0.1:7545 <GANACHE_ACCOUNT_PRIVATE_KEY>"
 */
public class DeployContract {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: DeployContract <rpcUrl> <privateKey>");
            System.exit(1);
        }

        String rpcUrl = args[0];
        String privateKey = args[1];

        Web3j web3j = Web3j.build(new HttpService(rpcUrl));
        Credentials credentials = Credentials.create(privateKey);
        StaticGasProvider gasProvider = new StaticGasProvider(
                BigInteger.valueOf(20_000_000_000L),
                BigInteger.valueOf(6_721_975L)
        );

        System.out.println("Deploying BlockHire contract to " + rpcUrl + " ...");

        BlockHire contract = BlockHire.deploy(
                web3j,
                credentials,
                BigInteger.valueOf(20_000_000_000L),
                BigInteger.valueOf(6_721_975L)
        ).send();

        System.out.println("=================================================");
        System.out.println("BlockHire contract deployed successfully.");
        System.out.println("Contract address: " + contract.getContractAddress());
        contract.getTransactionReceipt().ifPresent(r ->
                System.out.println("Deployment tx hash: " + r.getTransactionHash()));
        System.out.println("=================================================");
        System.out.println("Copy the contract address above into application.properties:");
        System.out.println("  app.blockchain.contract-address=<paste address here>");

        web3j.shutdown();
    }
}