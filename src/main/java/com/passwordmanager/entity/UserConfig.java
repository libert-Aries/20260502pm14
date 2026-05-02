package com.passwordmanager.entity;

import java.io.Serializable;

public class UserConfig implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String masterPasswordHash;
    private String encryptionKey;
    
    public UserConfig() {
    }
    
    public UserConfig(String masterPasswordHash, String encryptionKey) {
        this.masterPasswordHash = masterPasswordHash;
        this.encryptionKey = encryptionKey;
    }
    
    public String getMasterPasswordHash() {
        return masterPasswordHash;
    }
    
    public void setMasterPasswordHash(String masterPasswordHash) {
        this.masterPasswordHash = masterPasswordHash;
    }
    
    public String getEncryptionKey() {
        return encryptionKey;
    }
    
    public void setEncryptionKey(String encryptionKey) {
        this.encryptionKey = encryptionKey;
    }
}
