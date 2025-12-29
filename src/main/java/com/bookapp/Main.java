package com.bookapp;

import com.bookapp.database.DatabaseHandler;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        DatabaseHandler.initializeDB();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bookapp/views/login.fxml"));
        Scene scene = new Scene(loader.load(), 500, 400);

        String css = getClass().getResource("/com/bookapp/views/style.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setScene(scene);
        stage.setTitle("BookCloud Community");
        stage.setResizable(false); // Логин фиксированный
        stage.show();
    }

    public static void main(String[] args) { launch(args); }
}