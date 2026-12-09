package com.blockhire.backend.util;

import com.blockhire.backend.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

public final class PdfValidationUtil {

    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024; // 10MB
    private static final byte[] PDF_MAGIC = {0x25, 0x50, 0x44, 0x46}; // "%PDF"

    private PdfValidationUtil() {
    }

    public static void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException("No file was uploaded", HttpStatus.BAD_REQUEST);
        }

        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new ApiException("File is too large. Maximum allowed size is 10MB", HttpStatus.BAD_REQUEST);
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null || !originalName.toLowerCase().endsWith(".pdf")) {
            throw new ApiException("Only PDF files are allowed", HttpStatus.BAD_REQUEST);
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new ApiException("Only PDF files are allowed (invalid content type)", HttpStatus.BAD_REQUEST);
        }

        try {
            byte[] header = file.getBytes();
            if (header.length < 4 || !matchesPdfMagic(header)) {
                throw new ApiException("File does not appear to be a valid PDF", HttpStatus.BAD_REQUEST);
            }
        } catch (Exception e) {
            throw new ApiException("Unable to read uploaded file", HttpStatus.BAD_REQUEST);
        }
    }

    private static boolean matchesPdfMagic(byte[] header) {
        for (int i = 0; i < PDF_MAGIC.length; i++) {
            if (header[i] != PDF_MAGIC[i]) {
                return false;
            }
        }
        return true;
    }
}