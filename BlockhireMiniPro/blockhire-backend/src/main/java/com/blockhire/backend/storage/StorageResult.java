package com.blockhire.backend.storage;

/**
 * Result of a store() call. `reference` is what retrieve() needs later
 * (a local file path, or an IPFS CID). `ipfsCid` is populated only when
 * the storage backend is actually IPFS — null for local disk storage.
 */
public class StorageResult {

    private final String reference;
    private final String ipfsCid;

    public StorageResult(String reference, String ipfsCid) {
        this.reference = reference;
        this.ipfsCid = ipfsCid;
    }

    public String getReference() {
        return reference;
    }

    public String getIpfsCid() {
        return ipfsCid;
    }
}