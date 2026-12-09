package com.blockhire.backend.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalDiskStorageService implements DocumentStorageService {

    private final Path baseDir;

    public LocalDiskStorageService(@Value("${app.storage.local-dir:uploads}") String localDir) {
        this.baseDir = Paths.get(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(baseDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create local storage directory: " + baseDir, e);
        }
    }

    @Override
    public StorageResult store(byte[] content, String suggestedFileName) throws IOException {
        String safeName = UUID.randomUUID() + "_" + sanitize(suggestedFileName);
        Path target = baseDir.resolve(safeName);
        Files.write(target, content);
        return new StorageResult(target.toString(), null);
    }

    @Override
    public byte[] retrieve(String reference) throws IOException {
        return Files.readAllBytes(Paths.get(reference));
    }

    private String sanitize(String fileName) {
        return fileName == null ? "file.pdf" : fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}