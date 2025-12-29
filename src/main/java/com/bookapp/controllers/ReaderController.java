package com.bookapp.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.web.WebView;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.epub.EpubReader;
import nl.siegmann.epublib.domain.Resource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class ReaderController {
    @FXML private WebView webView;
    @FXML private Label bookTitleLabel;
    private MainController mainController;

    public void initData(String title, String path, MainController mc) {
        this.mainController = mc;
        bookTitleLabel.setText(title);

        try {
            File file = new File(path);
            if (!file.exists()) {
                showErrorMessage("Файл не найден: " + path);
                return;
            }

            String lowerPath = path.toLowerCase();
            if (lowerPath.endsWith(".pdf")) {
                renderPdfInside(file);
            } else if (lowerPath.endsWith(".epub")) {
                renderEpubInside(file);
            } else if (lowerPath.endsWith(".txt")) {
                loadTextContent(file);
            } else {
                showErrorMessage("Формат файла не поддерживается.");
            }
        } catch (Exception e) {
            showErrorMessage("Ошибка инициализации: " + e.getMessage());
        }
    }

    // --- РЕНДЕРИНГ PDF (КАК КАРТИНКИ) ---
    private void renderPdfInside(File file) {
        StringBuilder htmlBuilder = new StringBuilder();
        htmlBuilder.append("<html><head><style>")
                .append("body { background-color: #1a1a2e; margin: 0; display: flex; flex-direction: column; align-items: center; gap: 25px; padding: 30px; } ")
                .append("img { box-shadow: 0 15px 35px rgba(0,0,0,0.6); max-width: 90%; height: auto; border: 1px solid #303050; border-radius: 4px; }")
                .append("</style></head><body>");

        try (PDDocument document = PDDocument.load(file)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            int pageCount = document.getNumberOfPages();
            int maxPages = Math.min(pageCount, 30); // Ограничение для скорости

            for (int i = 0; i < maxPages; i++) {
                BufferedImage bim = pdfRenderer.renderImageWithDPI(i, 120);
                ByteArrayOutputStream os = new ByteArrayOutputStream();
                ImageIO.write(bim, "png", os);
                String base64Image = Base64.getEncoder().encodeToString(os.toByteArray());
                htmlBuilder.append("<img src='data:image/png;base64,").append(base64Image).append("' />");
            }

            htmlBuilder.append("</body></html>");
            webView.getEngine().loadContent(htmlBuilder.toString());
        } catch (Exception e) {
            showErrorMessage("Ошибка при чтении PDF: " + e.getMessage());
        }
    }

    // --- РЕНДЕРИНГ EPUB (КАК ТЕКСТОВУЮ ЛЕНТУ) ---
    private void renderEpubInside(File file) {
        try {
            EpubReader epubReader = new EpubReader();
            Book book = epubReader.readEpub(new FileInputStream(file));

            StringBuilder htmlBuilder = new StringBuilder();
            htmlBuilder.append("<html><head><style>")
                    .append("body { background-color: #1a1a2e; color: #ecf0f1; font-family: 'Segoe UI', sans-serif; ")
                    .append("padding: 50px; line-height: 1.8; text-align: justify; } ")
                    .append("h1, h2, h3 { color: #4facfe; text-align: center; } ")
                    .append("img { max-width: 80%; height: auto; display: block; margin: 25px auto; border-radius: 8px; } ")
                    .append(".chapter { margin-bottom: 50px; }")
                    .append("hr { border: 0; height: 1px; background: #303050; margin: 40px 0; }")
                    .append("</style></head><body>");

            // Добавляем обложку, если она есть
            if (book.getCoverImage() != null) {
                String base64Cover = Base64.getEncoder().encodeToString(book.getCoverImage().getData());
                htmlBuilder.append("<div style='text-align:center;'><img src='data:image/png;base64,")
                        .append(base64Cover).append("' /></div><hr>");
            }

            // Читаем все главы книги
            for (Resource resource : book.getContents()) {
                String rawHtml = new String(resource.getData(), StandardCharsets.UTF_8);
                Document doc = Jsoup.parse(rawHtml);
                String bodyContent = doc.body().html();

                htmlBuilder.append("<div class='chapter'>").append(bodyContent).append("</div><hr>");
            }

            htmlBuilder.append("</body></html>");
            webView.getEngine().loadContent(htmlBuilder.toString());

        } catch (Exception e) {
            showErrorMessage("Ошибка при чтении EPUB: " + e.getMessage());
        }
    }

    // --- ЧТЕНИЕ ТЕКСТА ---
    private void loadTextContent(File file) {
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            String content = new String(bytes, StandardCharsets.UTF_8);
            String safeContent = content.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");

            String html = "<html><head><style>" +
                    "body { font-family: 'Segoe UI', sans-serif; padding: 50px; line-height: 1.6; " +
                    "background-color: #1a1a2e; color: #ecf0f1; font-size: 20px; text-align: justify; }" +
                    "</style></head><body>" + safeContent + "</body></html>";

            webView.getEngine().loadContent(html);
        } catch (Exception e) {
            showErrorMessage("Ошибка при чтении TXT: " + e.getMessage());
        }
    }

    private void showErrorMessage(String msg) {
        String errorHtml = "<html><body style='background:#1a1a2e; color:#ff4b2b; padding:20px; font-family:sans-serif; text-align:center;'>" +
                "<h2>⚠️ Ошибка</h2><p>" + msg + "</p></body></html>";
        if (webView != null) {
            webView.getEngine().loadContent(errorHtml);
        }
    }

    @FXML void onBack() {
        if (mainController != null) mainController.showLibrary();
    }
}