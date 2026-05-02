package com.passwordmanager.entity;

public enum Category {
    SOCIAL("社交"),
    WORK("工作"),
    GAME("游戏");
    
    private final String description;
    
    Category(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static Category fromDescription(String description) {
        for (Category category : values()) {
            if (category.getDescription().equals(description)) {
                return category;
            }
        }
        throw new IllegalArgumentException("没有找到对应的分类: " + description);
    }
}
