package com.passwordmanager.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileIOUtils {
    private static final String DEFAULT_DATA_DIR = System.getProperty("user.home") + File.separator + "password_manager";
    private static final String DATA_FILE_NAME = "passwords.dat";
    private static final String CONFIG_FILE_NAME = "config.dat";
    
    public static String getDataFilePath() {
        ensureDirectoryExists();
        return DEFAULT_DATA_DIR + File.separator + DATA_FILE_NAME;
    }
    
    public static String getConfigFilePath() {
        ensureDirectoryExists();
        return DEFAULT_DATA_DIR + File.separator + CONFIG_FILE_NAME;
    }
    
    private static void ensureDirectoryExists() {
        File dir = new File(DEFAULT_DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    public static <T> void saveToFile(T object, String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(object);
        } catch (IOException e) {
            throw new RuntimeException("保存文件失败: " + filePath, e);
        }
    }
    
    @SuppressWarnings("unchecked")
    public static <T> T loadFromFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (T) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("读取文件失败: " + filePath, e);
        }
    }
    
    public static boolean fileExists(String filePath) {
        return new File(filePath).exists();
    }
    
    public static void deleteFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
    }
    
    public static void savePasswordList(List<?> passwordList) {
        saveToFile(new ArrayList<>(passwordList), getDataFilePath());
    }
    
    @SuppressWarnings("unchecked")
    public static <T> List<T> loadPasswordList() {
        List<T> list = loadFromFile(getDataFilePath());
        return list != null ? list : new ArrayList<>();
    }
}
