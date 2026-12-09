package com.blockhire.desktop.model;

public class ApplicationStatusUpdateRequest {
    private String status;

    public ApplicationStatusUpdateRequest() {}

    public ApplicationStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}