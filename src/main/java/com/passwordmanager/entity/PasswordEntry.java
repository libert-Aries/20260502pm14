package com.passwordmanager.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PasswordEntry implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String title;
    private String username;
    private String encryptedPassword;
    private Category category;
    private String notes;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    public PasswordEntry() {
        this.createTime = LocalDateTime.now();
        this.updateTime = this.createTime;
    }
    
    public PasswordEntry(String id, String title, String username, String encryptedPassword, 
                         Category category, String notes) {
        this.id = id;
        this.title = title;
        this.username = username;
        this.encryptedPassword = encryptedPassword;
        this.category = category;
        this.notes = notes;
        this.createTime = LocalDateTime.now();
        this.updateTime = this.createTime;
    }
    
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
        this.updateTime = LocalDateTime.now();
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
        this.updateTime = LocalDateTime.now();
    }
    
    public String getEncryptedPassword() {
        return encryptedPassword;
    }
    
    public void setEncryptedPassword(String encryptedPassword) {
        this.encryptedPassword = encryptedPassword;
        this.updateTime = LocalDateTime.now();
    }
    
    public Category getCategory() {
        return category;
    }
    
    public void setCategory(Category category) {
        this.category = category;
        this.updateTime = LocalDateTime.now();
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
        this.updateTime = LocalDateTime.now();
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    @Override
    public String toString() {
        return String.format("ID: %s%n标题: %s%n用户名: %s%n分类: %s%n备注: %s%n创建时间: %s%n更新时间: %s",
                id, title, username, category.getDescription(), 
                notes != null ? notes : "无", createTime, updateTime);
    }
}
