import java.util.ArrayList;
import java.util.List;

class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private List<String> borrowedBooks;
    private int booksIssued;
    private static final int MAX_BOOKS = 3;

    public User(String userId, String name, String email, String phone) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowedBooks = new ArrayList<>();
        this.booksIssued = 0;
    }

    public boolean canBorrowMore() {
        return booksIssued < MAX_BOOKS;
    }

    public void issueBook(String bookId) {
        borrowedBooks.add(bookId);
        booksIssued++;
    }

    public void returnBook(String bookId) {
        borrowedBooks.remove(bookId);
        booksIssued = Math.max(0, booksIssued - 1);
    }

    // Getters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<String> getBorrowedBooks() { return new ArrayList<>(borrowedBooks); }
    public int getBooksIssued() { return booksIssued; }

    @Override
    public String toString() {
        return String.format("ID: %s | Name: %s | Email: %s | Books Issued: %d",
                userId, name, email, booksIssued);
    }
}
