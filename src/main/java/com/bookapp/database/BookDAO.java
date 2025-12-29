package com.bookapp.database;

import com.bookapp.models.Book;
import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // Добавление книги
    public void addBook(String title, String author, String path, String uploader) {
        String sql = "INSERT INTO books(title, author, file_path, uploader) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, title);
            pstmt.setString(2, author);
            pstmt.setString(3, path);
            pstmt.setString(4, uploader);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ОБНОВЛЕННЫЙ МЕТОД: Удаление книги из базы И с диска
    public void deleteBook(int id) {
        // 1. Сначала находим путь к файлу, чтобы удалить его с ПК
        String selectSql = "SELECT file_path FROM books WHERE id = ?";
        String deleteSql = "DELETE FROM books WHERE id = ?";

        try (Connection conn = DatabaseHandler.getConnection()) {
            // Ищем путь
            try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    String filePath = rs.getString("file_path");
                    // Удаляем физический файл
                    File file = new File(filePath);
                    if (file.exists()) {
                        if (file.delete()) {
                            System.out.println("Файл удален с диска: " + filePath);
                        }
                    }
                }
            }

            // 2. Удаляем запись из базы данных
            try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
                System.out.println("Запись удалена из БД, ID: " + id);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Получение всех книг для библиотеки (с поиском)
    public List<Book> getAllBooks(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE title LIKE ? OR author LIKE ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("file_path"),
                        rs.getString("uploader")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }

    // Получение книг конкретного пользователя (для профиля)
    public List<Book> getBooksByUploader(String uploader) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE uploader = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, uploader);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("file_path"),
                        rs.getString("uploader")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }
}