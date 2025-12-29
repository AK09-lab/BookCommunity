package com.bookapp.controllers;

import com.bookapp.database.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import java.io.File;

public class EditProfileController {
    @FXML private TextField statusField;
    @FXML private TextArea bioArea;
    @FXML private Label pathLabel;

    private UserDAO userDAO = new UserDAO();
    private MainController mainController;
    private String selectedPhotoPath = "none";

    public void setMainController(MainController mc) {
        this.mainController = mc;
    }

    @FXML
    public void initialize() {
        String[] data = userDAO.getUserData(MainController.sessionUser);
        statusField.setText(data[0]);
        bioArea.setText(data[1]);
        selectedPhotoPath = data[2];
        pathLabel.setText(selectedPhotoPath.equals("none") ? "Фото не выбрано" : "Фото загружено");
    }

    @FXML
    void onSave() {
        userDAO.updateProfile(MainController.sessionUser, statusField.getText(), bioArea.getText(), selectedPhotoPath);
        if (mainController != null) {
            mainController.onProfile();
        }
    }

    @FXML
    void onCancel() {
        if (mainController != null) {
            mainController.onProfile();
        }
    }

    @FXML
    void onSelectPhoto() {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Картинки", "*.png", "*.jpg", "*.jpeg"));
        File f = fc.showOpenDialog(null);
        if (f != null) {
            // Сохраняем путь в формате URL (file:/...)
            selectedPhotoPath = f.toURI().toString();
            pathLabel.setText("Аватар выбран!");
        }
    }
}