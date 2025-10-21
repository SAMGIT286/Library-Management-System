import java.time.LocalDate;

class Book {
    private String bookId;
    private String title;
    private String author;
    private String category;
    private boolean isAvailable;
    private String issuedTo;
    private LocalDate issueDate;
    private LocalDate returnDate;

    public Book(String bookId, String title, String author, String category) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.category = category;
        this.isAvailable = true;
        this.issuedTo = null;
        this.issueDate = null;
        this.returnDate = null;
    }

    // Getters and Setters
    public String getBookId() { return bookId; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public String getIssuedTo() { return issuedTo; }
    public void setIssuedTo(String issuedTo) { this.issuedTo = issuedTo; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    @Override
    public String toString() {
        return String.format("ID: %s | Title: %s | Author: %s | Category: %s | Available: %s",
                bookId, title, author, category, isAvailable ? "Yes" : "No");
    }
}
