package org.example;

import org.example.db.DatabaseInitializer;
import org.example.web.WebServer;
public class Main {
    public static void main(String[] args) {
        System.out.println("Запуск информационно-справочной системы оптового склада...");
        try {
            System.out.println("Инициализация базы данных...");
            DatabaseInitializer.initialize();
            
            // Запуск веб-сервера
            WebServer webServer = new WebServer();
            webServer.start();
        } catch (Exception e) {
            System.err.println("Ошибка запуска сервера: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}