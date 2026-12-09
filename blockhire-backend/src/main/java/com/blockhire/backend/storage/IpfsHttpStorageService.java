package com.blockhire.backend.storage;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Talks directly to a local Kubo (go-ipfs) daemon's HTTP API
 * (default http://127.0.0.1:5001) using its multipart /api/v0/add
 * endpoint. No PDF bytes are ever sent anywhere else — this is the only
 * network call for document storage, and it never touches the
 * blockchain (that happens separately, hash-only, in DocumentService).
 */
@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "ipfs")
public class IpfsHttpStorageService implements DocumentStorageService {

    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String ipfsApiUrl;

    public IpfsHttpStorageService(@Value("${app.ipfs.api-url:http://127.0.0.1:5001}") String ipfsApiUrl) {
        this.ipfsApiUrl = ipfsApiUrl;
    }

    @Override
    public StorageResult store(byte[] content, String suggestedFileName) throws IOException {
        RequestBody fileBody = RequestBody.create(content, MediaType.parse("application/pdf"));
        RequestBody multipartBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", suggestedFileName, fileBody)
                .build();

        Request request = new Request.Builder()
                .url(ipfsApiUrl + "/api/v0/add?pin=true")
                .post(multipartBody)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("IPFS add failed: HTTP " + response.code()
                        + ". Is the IPFS daemon running at " + ipfsApiUrl + "?");
            }
            JsonNode json = objectMapper.readTree(response.body().string());
            if (!json.has("Hash")) {
                throw new IOException("Unexpected IPFS response, no Hash field: " + json);
            }
            String cid = json.get("Hash").asText();
            return new StorageResult(cid, cid);
        }
    }

    @Override
    public byte[] retrieve(String reference) throws IOException {
        Request request = new Request.Builder()
                .url(ipfsApiUrl + "/api/v0/cat?arg=" + reference)
                .post(RequestBody.create(new byte[0], null))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("IPFS cat failed: HTTP " + response.code());
            }
            return response.body().bytes();
        }
    }
}