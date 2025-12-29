package com.bookapp.controllers;
import com.bookapp.database.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField userField;
    @FXML private PasswordField passField;
    private UserDAO userDAO = new UserDAO();

    @FXML protected void onLoginClick() throws Exception {
        if (userDAO.loginUser(userField.getText(), passField.getText())) {
            MainController.sessionUser = userField.getText();
            Stage stage = (Stage) userField.getScene().getWindow();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bookapp/views/main_library.fxml"));
            Scene scene = new Scene(loader.load(), 1050, 750); // Большой размер для библиотеки

            scene.getStylesheets().add(getClass().getResource("/com/bookapp/views/style.css").toExternalForm());

            stage.setScene(scene);
            stage.setResizable(true); // Разрешаем менять размер библиотеке
            stage.setMinWidth(1000);
            stage.setMinHeight(700);
            stage.centerOnScreen();
        }
    }

    @FXML protected void onRegisterClick() {
        if(!userField.getText().isEmpty() && !passField.getText().isEmpty()) {
            userDAO.registerUser(userField.getText(), passField.getText());
            new Alert(Alert.AlertType.INFORMATION, "Вы зарегистрированы!").show();
        }
    }
}