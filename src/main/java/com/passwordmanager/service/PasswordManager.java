package com.passwordmanager.service;

import com.passwordmanager.entity.Category;
import com.passwordmanager.entity.PasswordEntry;
import com.passwordmanager.entity.UserConfig;
import com.passwordmanager.util.CryptoUtils;
import com.passwordmanager.util.FileIOUtils;

import javax.crypto.SecretKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

public class PasswordManager {
    private List<PasswordEntry> passwordEntries;
    private UserConfig userConfig;
    private SecretKey currentKey;
    private boolean isLoggedIn;
    
    public PasswordManager() {
        this.passwordEntries = new ArrayList<>();
        this.isLoggedIn = false;
    }
    
    public boolean isFirstTimeSetup() {
        return !FileIOUtils.fileExists(FileIOUtils.getConfigFilePath());
    }
    
    public boolean setupMasterPassword(String masterPassword) {
        if (masterPassword == null || masterPassword.length() < 4) {
            throw new IllegalArgumentException("主密码长度至少为4位");
        }
        
        String passwordHash = CryptoUtils.hashPassword(masterPassword);
        SecretKey key = CryptoUtils.generateKey();
        String keyString = CryptoUtils.keyToString(key);
        
        this.userConfig = new UserConfig(passwordHash, keyString);
        this.currentKey = key;
        this.isLoggedIn = true;
        
        FileIOUtils.saveToFile(userConfig, FileIOUtils.getConfigFilePath());
        FileIOUtils.savePasswordList(new ArrayList<>());
        
        return true;
    }
    
    public boolean login(String masterPassword) {
        if (isFirstTimeSetup()) {
            throw new IllegalStateException("请先设置主密码");
        }
        
        this.userConfig = FileIOUtils.loadFromFile(FileIOUtils.getConfigFilePath());
        
        String inputHash = CryptoUtils.hashPassword(masterPassword);
        if (inputHash.equals(userConfig.getMasterPasswordHash())) {
            this.currentKey = CryptoUtils.stringToKey(userConfig.getEncryptionKey());
            this.passwordEntries = FileIOUtils.loadPasswordList();
            this.isLoggedIn = true;
            return true;
        }
        
        return false;
    }
    
    public void logout() {
        this.isLoggedIn = false;
        this.currentKey = null;
        this.passwordEntries.clear();
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    private void checkLogin() {
        if (!isLoggedIn) {
            throw new IllegalStateException("请先登录");
        }
    }
    
    public boolean addPasswordEntry(String title, String username, String password, 
                                     Category category, String notes) {
        checkLogin();
        
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (category == null) {
            throw new IllegalArgumentException("分类不能为空");
        }
        
        String id = UUID.randomUUID().toString();
        String encryptedPassword = CryptoUtils.encrypt(password, currentKey);
        
        PasswordEntry entry = new PasswordEntry(id, title.trim(), username.trim(), 
                encryptedPassword, category, notes);
        
        passwordEntries.add(entry);
        saveData();
        
        return true;
    }
    
    public List<PasswordEntry> getAllEntries() {
        checkLogin();
        return new ArrayList<>(passwordEntries);
    }
    
    public Optional<PasswordEntry> getEntryById(String id) {
        checkLogin();
        return passwordEntries.stream()
                .filter(entry -> entry.getId().equals(id))
                .findFirst();
    }
    
    public String getDecryptedPassword(PasswordEntry entry) {
        checkLogin();
        return CryptoUtils.decrypt(entry.getEncryptedPassword(), currentKey);
    }
    
    public List<PasswordEntry> searchByTitle(String keyword) {
        checkLogin();
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllEntries();
        }
        
        final String searchKeyword = keyword.trim().toLowerCase();
        return passwordEntries.stream()
                .filter(entry -> entry.getTitle().toLowerCase().contains(searchKeyword))
                .collect(Collectors.toList());
    }
    
    public List<PasswordEntry> getEntriesByCategory(Category category) {
        checkLogin();
        if (category == null) {
            return getAllEntries();
        }
        
        return passwordEntries.stream()
                .filter(entry -> entry.getCategory() == category)
                .collect(Collectors.toList());
    }
    
    public boolean updateEntry(String id, String title, String username, String password,
                               Category category, String notes) {
        checkLogin();
        
        Optional<PasswordEntry> optionalEntry = getEntryById(id);
        if (!optionalEntry.isPresent()) {
            return false;
        }
        
        PasswordEntry entry = optionalEntry.get();
        
        if (title != null && !title.trim().isEmpty()) {
            entry.setTitle(title.trim());
        }
        if (username != null && !username.trim().isEmpty()) {
            entry.setUsername(username.trim());
        }
        if (password != null && !password.isEmpty()) {
            entry.setEncryptedPassword(CryptoUtils.encrypt(password, currentKey));
        }
        if (category != null) {
            entry.setCategory(category);
        }
        if (notes != null) {
            if (notes.isEmpty()) {
                entry.setNotes(null);
            } else {
                entry.setNotes(notes);
            }
        }
        
        saveData();
        return true;
    }
    
    public boolean deleteEntry(String id) {
        checkLogin();
        
        boolean removed = passwordEntries.removeIf(entry -> entry.getId().equals(id));
        if (removed) {
            saveData();
        }
        return removed;
    }
    
    private void saveData() {
        FileIOUtils.savePasswordList(passwordEntries);
    }
}
