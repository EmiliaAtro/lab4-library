package by.ipprpo.library.model;

public class Book {
    private final String id;
    private final String title;
    private final String author;
    private boolean isIssued;

    public Book(String id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isIssued = false;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public boolean isIssued() { return isIssued; }

    public void setIssued(boolean issued) {
        this.isIssued = issued;
    }
    public String getFormattedInfo() {
        String status = isIssued ? "выдана" : "в наличии";
        return String.format("[%s] «%s» — %s (%s)", id, title, author, status);
    }
}