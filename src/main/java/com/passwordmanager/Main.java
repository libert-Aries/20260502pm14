package com.passwordmanager;

import com.passwordmanager.ui.MainMenu;

public class Main {
    public static void main(String[] args) {
        try {
            MainMenu menu = new MainMenu();
            menu.start();
        } catch (Exception e) {
            System.out.println("程序运行出错: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
