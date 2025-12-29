package com.bookapp.controllers;

import com.bookapp.database.BookDAO;
import com.bookapp.models.Book;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class MainController {
    public static String sessionUser = "Гость";

    @FXML private BorderPane mainContainer;
    @FXML private VBox contentArea;
    @FXML private TableView<Book> bookTable;
    @FXML private TableColumn<Book, String> colTitle, colAuthor, colUploader;
    @FXML private TextField searchField;
    @FXML private Label welcomeLabel;
    @FXML private Button adminBtn;

    private BookDAO bookDAO = new BookDAO();
    private Node libraryView;

    @FXML
    public void initialize() {
        libraryView = contentArea;
        welcomeLabel.setText("Пользователь: " + sessionUser);

        if (adminBtn != null) {
            adminBtn.setVisible(sessionUser.equalsIgnoreCase("admin"));
            adminBtn.setManaged(sessionUser.equalsIgnoreCase("admin"));
        }

        colTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
        colAuthor.setCellValueFactory(new PropertyValueFactory<>("author"));
        colUploader.setCellValueFactory(new PropertyValueFactory<>("uploader"));
        loadData("");
    }

    private void loadData(String kw) {
        List<Book> books = bookDAO.getAllBooks(kw);
        bookTable.setItems(FXCollections.observableArrayList(books));
    }

    @FXML void showLibrary() {
        mainContainer.setCenter(libraryView);
        loadData("");
    }

    @FXML void onProfile() {
        showUserProfile(sessionUser);
    }

    @FXML void onCommunity() {
        switchView("/com/bookapp/views/community.fxml");
    }

    public void showUserProfile(String username) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bookapp/views/profile.fxml"));
            Node node = loader.load();
            ProfileController pc = loader.getController();
            pc.setMainController(this);
            pc.loadUserData(username);
            mainContainer.setCenter(node);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void switchView(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Node newNode = loader.load();
            Object controller = loader.getController();

            if (controller instanceof ProfileController) ((ProfileController) controller).setMainController(this);
            if (controller instanceof EditProfileController) ((EditProfileController) controller).setMainController(this);
            if (controller instanceof CommunityController) ((CommunityController) controller).setMainController(this);

            mainContainer.setCenter(newNode);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void onRead() {
        Book b = bookTable.getSelectionModel().getSelectedItem();
        if (b == null) return;

        try {
            String filePath = b.getFilePath();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bookapp/views/reader_view.fxml"));
            Node node = loader.load();

            ReaderController rc = loader.getController();
            rc.initData(b.getTitle(), filePath, this);

            mainContainer.setCenter(node);
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Не удалось запустить читалку: " + e.getMessage()).show();
        }
    }

    @FXML void onSearch() { loadData(searchField.getText()); }

    @FXML void onUpload() {
        FileChooser fc = new FileChooser();
        // ОБНОВЛЕНО: Добавлена поддержка *.epub в фильтр выбора файлов
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Книги", "*.txt", "*.pdf", "*.epub"));
        File sourceFile = fc.showOpenDialog(null);

        if (sourceFile != null) {
            try {
                File booksDir = new File("books");
                if (!booksDir.exists()) booksDir.mkdir();

                File destFile = new File(booksDir, sourceFile.getName());
                Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                // Сохраняем в базу (теперь база примет и epub, так как путь будет books/file.epub)
                bookDAO.addBook(sourceFile.getName(), "Автор неизвестен", "books/" + sourceFile.getName(), sessionUser);

                loadData("");
                new Alert(Alert.AlertType.INFORMATION, "Книга успешно загружена!").show();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Ошибка при загрузке файла").show();
            }
        }
    }

    @FXML void onDownload() {
        Book b = bookTable.getSelectionModel().getSelectedItem();
        if (b == null) return;
        FileChooser fc = new FileChooser();
        fc.setInitialFileName(new File(b.getFilePath()).getName());
        File dest = fc.showSaveDialog(null);
        if (dest != null) {
            try { Files.copy(new File(b.getFilePath()).toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING); } catch (Exception e) { e.printStackTrace(); }
        }
    }

    @FXML void onDelete() {
        Book b = bookTable.getSelectionModel().getSelectedItem();
        // Здесь должна быть логика удаления из БД через bookDAO.deleteBook(b.getId())
        if (b != null && (sessionUser.equalsIgnoreCase("admin") || b.getUploader().equals(sessionUser))) {
            // bookDAO.delete(b.getId()); // Добавь метод удаления в DAO, если его нет
            loadData("");
        }
    }

    @FXML void onLogout() throws Exception {
        Stage s = (Stage) mainContainer.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/bookapp/views/login.fxml"));
        Scene scene = new Scene(loader.load(), 500, 400);
        scene.getStylesheets().add(getClass().getResource("/com/bookapp/views/style.css").toExternalForm());
        s.setScene(scene);
        s.setResizable(false);
        s.centerOnScreen();
    }

    @FXML void onAdmin() { switchView("/com/bookapp/views/admin_panel.fxml"); }
    @FXML void onAbout() { new Alert(Alert.AlertType.INFORMATION, "BookCloud v1.0").show(); }
}