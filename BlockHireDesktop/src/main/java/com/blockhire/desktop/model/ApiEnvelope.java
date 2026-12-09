package com.blockhire.desktop.model;

import com.fasterxml.jackson.databind.JsonNode;

/** Mirrors the backend's ApiResponse<T> shape: { success, message, data }. */
public class ApiEnvelope {

    private boolean success;
    private String message;
    private JsonNode data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public JsonNode getData() {
        return data;
    }

    public void setData(JsonNode data) {
        this.data = data;
    }
}