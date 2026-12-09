// SPDX-License-Identifier: MIT
pragma solidity ^0.8.19;

/**
 * BlockHire — recruitment provenance and audit contract.
 *
 * Deployed to a LOCAL Ganache development chain only. This contract is
 * not deployed to Ethereum mainnet or any public testnet, and this
 * project makes no claim of mainnet deployment.
 *
 * Stores ONLY: document hashes, IPFS CIDs, and recruitment event
 * metadata. PDF file contents are never stored on-chain.
 */
contract BlockHire {

    struct DocumentRecord {
        uint256 studentId;
        string documentType;   // "RESUME" or "CERTIFICATE"
        string documentHash;   // SHA-256 hex digest of the file
        string ipfsCid;        // IPFS content identifier of the file
        uint256 timestamp;
        address recordedBy;
    }

    struct RecruitmentEvent {
        uint256 applicationId;
        string eventType;      // e.g. "SHORTLISTED", "SELECTED", "OFFERED"
        string eventData;      // free-form JSON/text describing the event
        uint256 timestamp;
        address recordedBy;
    }

    address public admin;

    // studentId => full append-only history of document records
    mapping(uint256 => DocumentRecord[]) private documentRecords;

    // applicationId => full append-only history of recruitment events
    mapping(uint256 => RecruitmentEvent[]) private recruitmentEvents;

    event DocumentHashRecorded(
        uint256 indexed studentId,
        string documentType,
        string documentHash,
        string ipfsCid,
        uint256 timestamp,
        address indexed recordedBy
    );

    event RecruitmentEventRecorded(
        uint256 indexed applicationId,
        string eventType,
        string eventData,
        uint256 timestamp,
        address indexed recordedBy
    );

    constructor() {
        admin = msg.sender;
    }

    /**
     * Records a document hash + IPFS CID for a student. Does NOT
     * overwrite prior records — every upload is appended, preserving
     * a full audit history even if a student re-uploads a document.
     */
    function recordDocumentHash(
        uint256 studentId,
        string memory documentType,
        string memory documentHash,
        string memory ipfsCid
    ) public returns (bool) {
        require(studentId > 0, "Invalid studentId");
        require(bytes(documentType).length > 0, "documentType required");
        require(bytes(documentHash).length > 0, "documentHash required");

        documentRecords[studentId].push(DocumentRecord({
            studentId: studentId,
            documentType: documentType,
            documentHash: documentHash,
            ipfsCid: ipfsCid,
            timestamp: block.timestamp,
            recordedBy: msg.sender
        }));

        emit DocumentHashRecorded(studentId, documentType, documentHash, ipfsCid, block.timestamp, msg.sender);
        return true;
    }

    /**
     * Verifies whether a given (studentId, documentType, documentHash)
     * combination was ever recorded on-chain. Read-only, no gas cost
     * for callers using eth_call.
     */
    function verifyDocument(
        uint256 studentId,
        string memory documentType,
        string memory documentHash
    ) public view returns (bool) {
        DocumentRecord[] memory records = documentRecords[studentId];
        for (uint256 i = 0; i < records.length; i++) {
            if (
                keccak256(bytes(records[i].documentType)) == keccak256(bytes(documentType)) &&
                keccak256(bytes(records[i].documentHash)) == keccak256(bytes(documentHash))
            ) {
                return true;
            }
        }
        return false;
    }

    function getDocumentRecords(uint256 studentId) public view returns (DocumentRecord[] memory) {
        return documentRecords[studentId];
    }

    function getDocumentRecordCount(uint256 studentId) public view returns (uint256) {
        return documentRecords[studentId].length;
    }

    /**
     * Records a recruitment pipeline event (shortlisted, selected,
     * offered, etc.) tied to an application, for immutable audit trail.
     */
    function recordRecruitmentEvent(
        uint256 applicationId,
        string memory eventType,
        string memory eventData
    ) public returns (bool) {
        require(applicationId > 0, "Invalid applicationId");
        require(bytes(eventType).length > 0, "eventType required");

        recruitmentEvents[applicationId].push(RecruitmentEvent({
            applicationId: applicationId,
            eventType: eventType,
            eventData: eventData,
            timestamp: block.timestamp,
            recordedBy: msg.sender
        }));

        emit RecruitmentEventRecorded(applicationId, eventType, eventData, block.timestamp, msg.sender);
        return true;
    }

    function getRecruitmentEvents(uint256 applicationId) public view returns (RecruitmentEvent[] memory) {
        return recruitmentEvents[applicationId];
    }

    function getRecruitmentEventCount(uint256 applicationId) public view returns (uint256) {
        return recruitmentEvents[applicationId].length;
    }
}