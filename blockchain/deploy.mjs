import fs from "fs";

const RPC_URL = "http://127.0.0.1:7545";
const GAS = "0x6691B7"; // 6,721,975

async function rpc(method, params = []) {
    const response = await fetch(RPC_URL, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            jsonrpc: "2.0",
            id: 1,
            method,
            params
        })
    });

    const json = await response.json();

    if (json.error) {
        throw new Error(JSON.stringify(json.error));
    }

    return json.result;
}

async function main() {
    console.log("Connecting to Ganache...");

    const accounts = await rpc("eth_accounts");

    if (!accounts || accounts.length === 0) {
        throw new Error("No Ganache accounts found.");
    }

    const deployer = accounts[0];

    console.log("Using Ganache account:");
    console.log(deployer);

    // Load the FRESH Hardhat artifact
    const artifactPath =
        "./artifacts/contracts/BlockHire.sol/BlockHire.json";

    const artifact = JSON.parse(
        fs.readFileSync(artifactPath, "utf8")
    );

    const bytecode = artifact.bytecode;

    if (!bytecode || bytecode === "0x") {
        throw new Error("Hardhat artifact contains no bytecode.");
    }

    console.log("Fresh Hardhat bytecode loaded.");
    console.log("Bytecode length:", bytecode.length);
    console.log("Deploying BlockHire.sol...");

    const txHash = await rpc("eth_sendTransaction", [{
        from: deployer,
        data: bytecode,
        gas: GAS
    }]);

    console.log("Deployment transaction:");
    console.log(txHash);

    console.log("Waiting for Ganache to mine the transaction...");

    let receipt = null;

    for (let i = 0; i < 30; i++) {
        receipt = await rpc(
            "eth_getTransactionReceipt",
            [txHash]
        );

        if (receipt) {
            break;
        }

        await new Promise(resolve =>
            setTimeout(resolve, 1000)
        );
    }

    if (!receipt) {
        throw new Error(
            "Deployment transaction was not mined within 30 seconds."
        );
    }

    if (receipt.status !== "0x1") {
        throw new Error(
            "Deployment transaction failed. Status: " +
            receipt.status
        );
    }

    console.log("");
    console.log("======================================");
    console.log("BLOCKHIRE CONTRACT DEPLOYED");
    console.log("======================================");
    console.log("Contract Address:");
    console.log(receipt.contractAddress);
    console.log("");
    console.log("Transaction Hash:");
    console.log(receipt.transactionHash);
    console.log("");
    console.log("Block Number:");
    console.log(parseInt(receipt.blockNumber, 16));
    console.log("======================================");
}

main().catch(error => {
    console.error("");
    console.error("DEPLOYMENT FAILED");
    console.error(error.message);
    process.exit(1);
});