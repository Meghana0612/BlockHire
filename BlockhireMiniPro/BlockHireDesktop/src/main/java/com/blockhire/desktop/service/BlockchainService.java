package com.blockhire.desktop.service;

import com.blockhire.desktop.model.*;

import java.util.List;

public class BlockchainService {
    private final ApiService api = new ApiService();

    public BlockchainRecordDTO recordDocument(BlockchainDocumentRequest request) {
        return api.post("/blockchain/document", request, BlockchainRecordDTO.class);
    }

    public DocumentVerifyResponse verifyDocument(Long studentId, String documentType, String documentHash) {
        String path = "/blockchain/document/verify?studentId=" + studentId
                + "&documentType=" + documentType
                + "&documentHash=" + documentHash;
        return api.get(path, DocumentVerifyResponse.class);
    }

    public RecruitmentEventDTO recordEvent(RecruitmentEventRequest request) {
        return api.post("/blockchain/event", request, RecruitmentEventDTO.class);
    }

    public List<RecruitmentEventDTO> getEvents(Long applicationId) {
        return api.getList("/blockchain/events/" + applicationId, RecruitmentEventDTO.class);
    }
}