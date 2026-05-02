package com.passwordmanager.ui;

import com.passwordmanager.entity.Category;
import com.passwordmanager.entity.PasswordEntry;
import com.passwordmanager.service.PasswordManager;
import com.passwordmanager.util.CryptoUtils;

import java.util.List;
import java.util.Scanner;

public class MainMenu {
    private final PasswordManager passwordManager;
    private final Scanner scanner;
    private boolean running;
    
    public MainMenu() {
        this.passwordManager = new PasswordManager();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    public void start() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      个人密码管理器 v1.0");
        System.out.println("========================================");
        System.out.println();
        
        if (passwordManager.isFirstTimeSetup()) {
            setupFirstTime();
        } else {
            login();
        }
        
        if (passwordManager.isLoggedIn()) {
            showMainMenu();
        }
        
        scanner.close();
    }
    
    private void setupFirstTime() {
        System.out.println(">>> 首次使用，请设置主密码 <<<");
        System.out.println();
        
        while (true) {
            System.out.print("请输入主密码（至少4位）: ");
            String password = scanner.nextLine().trim();
            
            System.out.print("请再次输入主密码: ");
            String confirmPassword = scanner.nextLine().trim();
            
            if (!password.equals(confirmPassword)) {
                System.out.println("\n错误：两次输入的密码不一致，请重试！\n");
                continue;
            }
            
            try {
                passwordManager.setupMasterPassword(password);
                System.out.println("\n主密码设置成功！\n");
                pause();
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("\n错误：" + e.getMessage() + "\n");
            }
        }
    }
    
    private void login() {
        System.out.println(">>> 请登录 <<<");
        System.out.println();
        
        int maxAttempts = 3;
        int attempts = 0;
        
        while (attempts < maxAttempts) {
            System.out.print("请输入主密码: ");
            String password = scanner.nextLine().trim();
            
            try {
                if (passwordManager.login(password)) {
                    System.out.println("\n登录成功！\n");
                    pause();
                    return;
                } else {
                    attempts++;
                    int remaining = maxAttempts - attempts;
                    if (remaining > 0) {
                        System.out.println("\n密码错误，剩余尝试次数: " + remaining + "\n");
                    }
                }
            } catch (Exception e) {
                System.out.println("\n错误：" + e.getMessage() + "\n");
                attempts++;
            }
        }
        
        System.out.println("\n尝试次数过多，程序退出。\n");
        running = false;
    }
    
    private void showMainMenu() {
        while (running) {
            clearScreen();
            System.out.println("========================================");
            System.out.println("      个人密码管理器 - 主菜单");
            System.out.println("========================================");
            System.out.println();
            System.out.println("  1. 添加新密码");
            System.out.println("  2. 查看所有密码");
            System.out.println("  3. 按分类查看");
            System.out.println("  4. 搜索密码");
            System.out.println("  5. 修改密码");
            System.out.println("  6. 删除密码");
            System.out.println("  7. 密码生成器");
            System.out.println("  8. 退出登录");
            System.out.println("  0. 退出程序");
            System.out.println();
            System.out.print("请选择操作（0-8）: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addPassword();
                    break;
                case "2":
                    viewAllPasswords();
                    break;
                case "3":
                    viewByCategory();
                    break;
                case "4":
                    searchPasswords();
                    break;
                case "5":
                    updatePassword();
                    break;
                case "6":
                    deletePassword();
                    break;
                case "7":
                    passwordGenerator();
                    break;
                case "8":
                    logout();
                    break;
                case "0":
                    exitProgram();
                    break;
                default:
                    System.out.println("\n无效的选择，请重新输入！\n");
                    pause();
            }
        }
    }
    
    private void addPassword() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      添加新密码");
        System.out.println("========================================");
        System.out.println();
        
        System.out.print("标题（如：微信）: ");
        String title = scanner.nextLine().trim();
        
        System.out.print("用户名/账号: ");
        String username = scanner.nextLine().trim();
        
        System.out.print("密码（输入 'gen' 生成随机密码）: ");
        String password = scanner.nextLine().trim();
        
        if (password.equalsIgnoreCase("gen")) {
            password = generateRandomPassword();
            System.out.println("\n生成的密码: " + password);
        }
        
        System.out.println("\n请选择分类:");
        System.out.println("  1. 社交");
        System.out.println("  2. 工作");
        System.out.println("  3. 游戏");
        System.out.print("请选择（1-3）: ");
        
        Category category = null;
        while (category == null) {
            String catChoice = scanner.nextLine().trim();
            switch (catChoice) {
                case "1":
                    category = Category.SOCIAL;
                    break;
                case "2":
                    category = Category.WORK;
                    break;
                case "3":
                    category = Category.GAME;
                    break;
                default:
                    System.out.print("无效的选择，请重新输入（1-3）: ");
            }
        }
        
        System.out.print("备注（可选）: ");
        String notes = scanner.nextLine().trim();
        if (notes.isEmpty()) {
            notes = null;
        }
        
        try {
            passwordManager.addPasswordEntry(title, username, password, category, notes);
            System.out.println("\n密码添加成功！\n");
        } catch (IllegalArgumentException e) {
            System.out.println("\n添加失败：" + e.getMessage() + "\n");
        }
        
        pause();
    }
    
    private void viewAllPasswords() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      所有密码列表");
        System.out.println("========================================");
        System.out.println();
        
        List<PasswordEntry> entries = passwordManager.getAllEntries();
        
        if (entries.isEmpty()) {
            System.out.println("暂无密码记录。\n");
        } else {
            displayPasswordList(entries);
        }
        
        pause();
    }
    
    private void viewByCategory() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      按分类查看");
        System.out.println("========================================");
        System.out.println();
        System.out.println("  1. 社交");
        System.out.println("  2. 工作");
        System.out.println("  3. 游戏");
        System.out.println("  4. 返回");
        System.out.print("请选择分类（1-4）: ");
        
        String choice = scanner.nextLine().trim();
        Category category = null;
        
        switch (choice) {
            case "1":
                category = Category.SOCIAL;
                break;
            case "2":
                category = Category.WORK;
                break;
            case "3":
                category = Category.GAME;
                break;
            case "4":
                return;
            default:
                System.out.println("\n无效的选择！\n");
                pause();
                return;
        }
        
        clearScreen();
        System.out.println("========================================");
        System.out.println("      分类: " + category.getDescription());
        System.out.println("========================================");
        System.out.println();
        
        List<PasswordEntry> entries = passwordManager.getEntriesByCategory(category);
        
        if (entries.isEmpty()) {
            System.out.println("该分类下暂无密码记录。\n");
        } else {
            displayPasswordList(entries);
        }
        
        pause();
    }
    
    private void searchPasswords() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      搜索密码");
        System.out.println("========================================");
        System.out.println();
        
        System.out.print("请输入搜索关键词（标题）: ");
        String keyword = scanner.nextLine().trim();
        
        List<PasswordEntry> entries = passwordManager.searchByTitle(keyword);
        
        System.out.println();
        if (entries.isEmpty()) {
            System.out.println("未找到匹配的密码记录。\n");
        } else {
            System.out.println("找到 " + entries.size() + " 条记录：\n");
            displayPasswordList(entries);
        }
        
        pause();
    }
    
    private void updatePassword() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      修改密码");
        System.out.println("========================================");
        
        PasswordEntry entry = selectEntryByIndex("修改");
        if (entry == null) {
            return;
        }
        
        String id = entry.getId();
        
        System.out.println("\n----------------------------------------");
        System.out.println("当前记录信息:");
        System.out.println("  标题: " + entry.getTitle());
        System.out.println("  用户名: " + entry.getUsername());
        System.out.println("  密码: " + passwordManager.getDecryptedPassword(entry));
        System.out.println("  分类: " + entry.getCategory().getDescription());
        System.out.println("  备注: " + (entry.getNotes() != null ? entry.getNotes() : "无"));
        System.out.println("----------------------------------------");
        System.out.println();
        System.out.println("（留空则不修改，备注输入 'clear' 清空）");
        System.out.println();
        
        System.out.print("新标题: ");
        String newTitle = scanner.nextLine().trim();
        if (newTitle.isEmpty()) {
            newTitle = null;
        }
        
        System.out.print("新用户名: ");
        String newUsername = scanner.nextLine().trim();
        if (newUsername.isEmpty()) {
            newUsername = null;
        }
        
        System.out.print("新密码（输入 'gen' 生成随机密码）: ");
        String newPassword = scanner.nextLine().trim();
        if (newPassword.isEmpty()) {
            newPassword = null;
        } else if (newPassword.equalsIgnoreCase("gen")) {
            newPassword = generateRandomPassword();
            System.out.println("\n生成的新密码: " + newPassword);
        }
        
        System.out.println("\n新分类:");
        System.out.println("  1. 社交");
        System.out.println("  2. 工作");
        System.out.println("  3. 游戏");
        System.out.print("选择或按回车保持原分类: ");
        Category newCategory = null;
        String catChoice = scanner.nextLine().trim();
        if (!catChoice.isEmpty()) {
            switch (catChoice) {
                case "1":
                    newCategory = Category.SOCIAL;
                    break;
                case "2":
                    newCategory = Category.WORK;
                    break;
                case "3":
                    newCategory = Category.GAME;
                    break;
            }
        }
        
        System.out.print("\n新备注（输入 'clear' 清空）: ");
        String newNotesInput = scanner.nextLine().trim();
        String newNotes;
        if (newNotesInput.isEmpty()) {
            newNotes = null;
        } else if (newNotesInput.equalsIgnoreCase("clear")) {
            newNotes = "";
        } else {
            newNotes = newNotesInput;
        }
        
        try {
            boolean success = passwordManager.updateEntry(id, newTitle, newUsername, 
                    newPassword, newCategory, newNotes);
            if (success) {
                System.out.println("\n密码修改成功！\n");
            } else {
                System.out.println("\n修改失败！\n");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\n修改失败：" + e.getMessage() + "\n");
        }
        
        pause();
    }
    
    private void deletePassword() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      删除密码");
        System.out.println("========================================");
        
        PasswordEntry entry = selectEntryByIndex("删除");
        if (entry == null) {
            return;
        }
        
        System.out.println("\n----------------------------------------");
        System.out.println("要删除的记录:");
        System.out.println("  标题: " + entry.getTitle());
        System.out.println("  用户名: " + entry.getUsername());
        System.out.println("  密码: " + passwordManager.getDecryptedPassword(entry));
        System.out.println("  分类: " + entry.getCategory().getDescription());
        System.out.println("  备注: " + (entry.getNotes() != null ? entry.getNotes() : "无"));
        System.out.println("----------------------------------------");
        
        System.out.print("\n确认删除？（Y/N）: ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        
        if (confirm.equals("Y")) {
            boolean deleted = passwordManager.deleteEntry(entry.getId());
            if (deleted) {
                System.out.println("\n删除成功！\n");
            } else {
                System.out.println("\n删除失败！\n");
            }
        } else {
            System.out.println("\n已取消删除。\n");
        }
        
        pause();
    }
    
    private void passwordGenerator() {
        clearScreen();
        System.out.println("========================================");
        System.out.println("      密码生成器");
        System.out.println("========================================");
        System.out.println();
        
        System.out.print("密码长度（默认16）: ");
        String lengthStr = scanner.nextLine().trim();
        int length = 16;
        if (!lengthStr.isEmpty()) {
            try {
                length = Integer.parseInt(lengthStr);
                if (length < 4) {
                    length = 4;
                }
            } catch (NumberFormatException e) {
                // 使用默认值
            }
        }
        
        System.out.print("包含大写字母？（Y/N，默认Y）: ");
        String includeUpper = scanner.nextLine().trim().toUpperCase();
        boolean useUpper = !includeUpper.equals("N");
        
        System.out.print("包含数字？（Y/N，默认Y）: ");
        String includeNumbers = scanner.nextLine().trim().toUpperCase();
        boolean useNumbers = !includeNumbers.equals("N");
        
        System.out.print("包含特殊符号？（Y/N，默认Y）: ");
        String includeSymbols = scanner.nextLine().trim().toUpperCase();
        boolean useSymbols = !includeSymbols.equals("N");
        
        String password = CryptoUtils.generatePassword(length, useUpper, useNumbers, useSymbols);
        
        System.out.println("\n生成的密码: " + password);
        System.out.println();
        
        pause();
    }
    
    private String generateRandomPassword() {
        return CryptoUtils.generatePassword(16, true, true, true);
    }
    
    private PasswordEntry selectEntryByIndex(String operationName) {
        List<PasswordEntry> allEntries = passwordManager.getAllEntries();
        
        if (allEntries.isEmpty()) {
            System.out.println("\n暂无密码记录，无法" + operationName + "。\n");
            pause();
            return null;
        }
        
        System.out.println("\n请选择要" + operationName + "的记录：");
        System.out.println("----------------------------------------");
        for (int i = 0; i < allEntries.size(); i++) {
            PasswordEntry entry = allEntries.get(i);
            System.out.println("  " + (i + 1) + ". 标题: " + entry.getTitle() + 
                               " | 用户名: " + entry.getUsername() + 
                               " | 分类: " + entry.getCategory().getDescription());
        }
        System.out.println("  0. 取消");
        System.out.println("----------------------------------------");
        
        while (true) {
            System.out.print("请输入序号: ");
            String input = scanner.nextLine().trim();
            
            try {
                int choice = Integer.parseInt(input);
                
                if (choice == 0) {
                    System.out.println("\n已取消" + operationName + "。\n");
                    pause();
                    return null;
                }
                
                if (choice >= 1 && choice <= allEntries.size()) {
                    return allEntries.get(choice - 1);
                }
                
                System.out.print("无效的序号，请重新输入（0-" + allEntries.size() + "）: ");
            } catch (NumberFormatException e) {
                System.out.print("请输入有效的数字: ");
            }
        }
    }
    
    private void displayPasswordList(List<PasswordEntry> entries) {
        int index = 1;
        for (PasswordEntry entry : entries) {
            System.out.println("-------- 记录 " + index + " --------");
            System.out.println("ID: " + entry.getId());
            System.out.println("标题: " + entry.getTitle());
            System.out.println("用户名: " + entry.getUsername());
            System.out.println("密码: " + passwordManager.getDecryptedPassword(entry));
            System.out.println("分类: " + entry.getCategory().getDescription());
            System.out.println("备注: " + (entry.getNotes() != null ? entry.getNotes() : "无"));
            System.out.println();
            index++;
        }
    }
    
    private void logout() {
        System.out.print("\n确认退出登录？（Y/N）: ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        
        if (confirm.equals("Y")) {
            passwordManager.logout();
            System.out.println("\n已退出登录。\n");
            pause();
            start();
        }
    }
    
    private void exitProgram() {
        System.out.print("\n确认退出程序？（Y/N）: ");
        String confirm = scanner.nextLine().trim().toUpperCase();
        
        if (confirm.equals("Y")) {
            passwordManager.logout();
            running = false;
            System.out.println("\n感谢使用个人密码管理器，再见！\n");
        }
    }
    
    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    private void pause() {
        System.out.print("按回车键继续...");
        scanner.nextLine();
    }
}
