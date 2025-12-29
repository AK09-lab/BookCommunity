package com.bookapp.database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    // ... твои методы loginUser, registerUser, updateProfile, getUserData остаются без изменений ...

    public List<String> getAllUsers() {
        List<String> users = new ArrayList<>();
        String sql = "SELECT username FROM users";
        try (Connection conn = DatabaseHandler.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                users.add(rs.getString("username"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return users;
    }

    // Скопируй сюда свои существующие методы из старого UserDAO
    public boolean loginUser(String user, String pass) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user); pstmt.setString(2, pass);
            return pstmt.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    public void registerUser(String user, String pass) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user); pstmt.setString(2, pass);
            pstmt.executeUpdate();
        } catch (SQLException e) { }
    }

    public String[] getUserData(String username) {
        String sql = "SELECT status, bio, profile_pic FROM users WHERE username = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return new String[]{rs.getString("status"), rs.getString("bio"), rs.getString("profile_pic")};
        } catch (SQLException e) { }
        return new String[]{"Новичок", "Обо мне...", "none"};
    }

    public void updateProfile(String username, String status, String bio, String picPath) {
        String sql = "UPDATE users SET status = ?, bio = ?, profile_pic = ? WHERE username = ?";
        try (Connection conn = DatabaseHandler.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status); pstmt.setString(2, bio); pstmt.setString(3, picPath); pstmt.setString(4, username);
            pstmt.executeUpdate();
        } catch (SQLException e) { }
    }
}