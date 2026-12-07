package edu.haramaya.cosc3053.day18;

public class Book {
    private static int isbnCounter = 1001;

    private final String isbn;
    private final String title;
    private final String author;
    private final String category;
    private boolean available;
    private String borrowedByMemberId;

    public Book(String title, String author, String category) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Book Title must not be blank.");
        }
        this.isbn = "ISBN-" + (isbnCounter++);
        this.title = title.trim();
        this.author = (author == null || author.isBlank()) ? "Unknown" : author.trim();
        this.category = (category == null || category.isBlank()) ? "General" : category.trim();
        this.available = true;
    }

    public void markBorrowed(String memberId) {
        if (!this.available) {
            throw new IllegalStateException("Invariant violation: Book is already borrowed.");
        }
        this.available = false;
        this.borrowedByMemberId = memberId;
    }

    public void markReturned() {
        if (this.available) {
            throw new IllegalStateException("Invariant violation: Book is already available.");
        }
        this.available = true;
        this.borrowedByMemberId = null;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public String getBorrowedByMemberId() { return borrowedByMemberId; }

    @Override
    public String toString() {
        String status = available ? "✅ Available" : "❌ Borrowed by [" + borrowedByMemberId + "]";
        return String.format("[%s] \"%s\" by %s | Category: %s | %s", isbn, title, author, category, status);
    }
}
