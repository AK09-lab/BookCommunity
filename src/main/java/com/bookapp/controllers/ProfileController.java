package com.bookapp.controllers;

import com.bookapp.database.BookDAO;
import com.bookapp.database.UserDAO;
import com.bookapp.models.Book;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.io.File;
import java.util.List;

public class ProfileController {
    @FXML private Label userLabel, statusLabel, bioLabel, countLabel;
    @FXML private Circle avatarCircle;
    @FXML private Button editBtn;
    @FXML private TableView<Book> userBooksTable;
    @FXML private TableColumn<Book, String> colUserBookTitle;

    private UserDAO userDAO = new UserDAO();
    private BookDAO bookDAO = new BookDAO();
    private MainController mainController;

    public void setMainController(MainController mc) {
        this.mainController = mc;
    }

    @FXML
    public void initialize() {
        if (colUserBookTitle != null) {
            colUserBookTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        }
        setupAvatarAnimations();
        setupTableContextMenu();
    }

    private void setupTableContextMenu() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem deleteItem = new MenuItem("Удалить книгу");
        deleteItem.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        deleteItem.setOnAction(event -> {
            Book selectedBook = userBooksTable.getSelectionModel().getSelectedItem();
            if (selectedBook != null) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Удаление");
                alert.setHeaderText("Удалить книгу?");
                alert.setContentText(selectedBook.getTitle());

                if (alert.showAndWait().get() == ButtonType.OK) {
                    bookDAO.deleteBook(selectedBook.getId());
                    loadUserData(userLabel.getText());
                }
            }
        });

        contextMenu.getItems().add(deleteItem);

        userBooksTable.setRowFactory(tv -> {
            TableRow<Book> row = new TableRow<>();
            row.contextMenuProperty().bind(
                    javafx.beans.binding.Bindings.when(row.emptyProperty().or(
                                    javafx.beans.binding.Bindings.createBooleanBinding(
                                            () -> !userLabel.getText().equals(MainController.sessionUser),
                                            userLabel.textProperty())
                            ))
                            .then((ContextMenu) null)
                            .otherwise(contextMenu)
            );
            return row;
        });
    }

    public void loadUserData(String username) {
        String[] data = userDAO.getUserData(username);
        List<Book> books = bookDAO.getBooksByUploader(username);

        userLabel.setText(username);
        statusLabel.setText(data[0] != null ? data[0].toUpperCase() : "НОВИЧОК");
        bioLabel.setText(data[1] != null ? data[1] : "Информация отсутствует");
        countLabel.setText(String.valueOf(books.size()));

        boolean isMyProfile = username.equals(MainController.sessionUser);
        editBtn.setVisible(isMyProfile);
        editBtn.setManaged(isMyProfile);

        // --- ОБНОВЛЕННЫЙ БЛОК: ИСПРАВЛЕНИЕ ПУТЕЙ И ОРИГИНАЛЬНЫЙ РАЗМЕР ---
        if (data[2] != null && !data[2].equals("none")) {
            try {
                String rawPath = data[2];
                String finalUrl;

                // Если это не веб-ссылка, обрабатываем как локальный файл
                if (!rawPath.startsWith("http") && !rawPath.startsWith("file:")) {
                    File file = new File(rawPath);
                    if (file.exists()) {
                        finalUrl = file.toURI().toString(); // Превращает C:\path в file:/C:/path
                    } else {
                        finalUrl = rawPath; // Пробуем как есть, если File не нашел
                    }
                } else {
                    finalUrl = rawPath;
                }

                // Загружаем картинку в оригинальном размере. false = ждать загрузки.
                Image img = new Image(finalUrl, false);

                if (!img.isError()) {
                    // Используем ImagePattern для сохранения пропорций (Crop-эффект)
                    avatarCircle.setFill(new ImagePattern(img, 0, 0, 1, 1, true));
                } else {
                    System.out.println("Ошибка JavaFX: Не удалось прочитать Image по адресу: " + finalUrl);
                    avatarCircle.setFill(javafx.scene.paint.Color.web("#34495e"));
                }
            } catch (Exception e) {
                System.out.println("Критическая ошибка фото: " + e.getMessage());
                avatarCircle.setFill(javafx.scene.paint.Color.web("#34495e"));
            }
        } else {
            avatarCircle.setFill(javafx.scene.paint.Color.web("#34495e"));
        }

        userBooksTable.setItems(FXCollections.observableArrayList(books));
    }

    @FXML
    void onGoBack() {
        if (mainController != null) mainController.showLibrary();
    }

    @FXML
    void onEditOpen() {
        if (mainController != null) mainController.switchView("/com/bookapp/views/edit_profile.fxml");
    }

    private void setupAvatarAnimations() {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), avatarCircle);
        avatarCircle.setOnMouseEntered(e -> { st.setToX(1.1); st.setToY(1.1); st.play(); });
        avatarCircle.setOnMouseExited(e -> { st.setToX(1.0); st.setToY(1.0); st.play(); });
    }
}