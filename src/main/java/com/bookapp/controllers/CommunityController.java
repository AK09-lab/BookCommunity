package com.bookapp.controllers;

import com.bookapp.database.UserDAO;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

public class CommunityController {
    @FXML private ListView<String> userList;
    private UserDAO userDAO = new UserDAO();
    private MainController mainController;

    public void setMainController(MainController mc) {
        this.mainController = mc;
        userList.setItems(FXCollections.observableArrayList(userDAO.getAllUsers()));
    }

    @FXML
    void onUserClick() {
        String selected = userList.getSelectionModel().getSelectedItem();
        if (selected != null && mainController != null) {
            mainController.showUserProfile(selected);
        }
    }
}