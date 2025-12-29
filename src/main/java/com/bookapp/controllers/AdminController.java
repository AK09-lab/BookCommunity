package com.bookapp.controllers;

import com.bookapp.database.DatabaseHandler;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.sql.*;

public class AdminController {
    @FXML private Label totalUsersLabel;
    @FXML private Label totalBooksLabel;

    @FXML
    public void initialize() {
        // Дополнительная проверка: если в сессии не admin, ничего не показываем
        if (!MainController.sessionUser.equalsIgnoreCase("admin")) {
            totalUsersLabel.setText("Доступ запрещен");
            return;
        }

        try (Connection conn = DatabaseHandler.getConnection()) {
            ResultSet rs1 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM users");
            if (rs1.next()) totalUsersLabel.setText("Всего пользователей: " + rs1.getInt(1));

            ResultSet rs2 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM books");
            if (rs2.next()) totalBooksLabel.setText("Всего книг в базе: " + rs2.getInt(1));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}