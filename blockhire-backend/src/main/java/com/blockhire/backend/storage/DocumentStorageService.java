package com.blockhire.backend.storage;

import java.io.IOException;

/**
 * Abstraction over "where uploaded document bytes physically live".
 * Exactly one implementation is active at a time, selected by
 * app.storage.provider (local | ipfs). DocumentService depends only on
 * this interface — swapping providers requires no change there.
 */
public interface DocumentStorageService {

    StorageResult store(byte[] content, String suggestedFileName) throws IOException;

    byte[] retrieve(String reference) throws IOException;
}