import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class Transaction {
    private String transactionId;
    private String bookId;
    private String userId;
    private String bookTitle;
    private String userName;
    private LocalDateTime timestamp;
    private String type; // "ISSUE" or "RETURN"

    public Transaction(String transactionId, String bookId, String userId,
                       String bookTitle, String userName, String type) {
        this.transactionId = transactionId;
        this.bookId = bookId;
        this.userId = userId;
        this.bookTitle = bookTitle;
        this.userName = userName;
        this.timestamp = LocalDateTime.now();
        this.type = type;
    }

    // Getters
    public String getTransactionId() { return transactionId; }
    public String getBookId() { return bookId; }
    public String getUserId() { return userId; }
    public String getBookTitle() { return bookTitle; }
    public String getUserName() { return userName; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getType() { return type; }

    // For GUI table: return date/time string
    public String getDateString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return timestamp.format(formatter);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Book: %s (ID: %s) | User: %s (ID: %s) | Time: %s",
                type, type.equals("ISSUE") ? "Issued" : "Returned",
                bookTitle, bookId, userName, userId, getDateString());
    }
}
