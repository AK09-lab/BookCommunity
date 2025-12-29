package com.bookapp.database;

import java.sql.*;

public class DatabaseHandler {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:library.db");
    }

    public static void initializeDB() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // Таблица пользователей с полями для профиля
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE, " +
                    "password TEXT, " +
                    "status TEXT DEFAULT 'Новичок', " +
                    "bio TEXT DEFAULT 'Обо мне...', " +
                    "profile_pic TEXT DEFAULT 'none')");

            // Таблица книг
            stmt.execute("CREATE TABLE IF NOT EXISTS books (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "title TEXT, " +
                    "author TEXT, " +
                    "file_path TEXT, " +
                    "uploader TEXT)");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}