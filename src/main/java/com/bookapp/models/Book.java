package com.bookapp.models;

public class Book {
    private int id;
    private String title, author, filePath, uploader;

    public Book(int id, String title, String author, String filePath, String uploader) {
        this.id = id; this.title = title; this.author = author; this.filePath = filePath; this.uploader = uploader;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getFilePath() { return filePath; }
    public String getUploader() { return uploader; }
}