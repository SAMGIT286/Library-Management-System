import java.time.LocalDate;
import java.util.*;

class LibrarySystem {
    private HashMap<String, Book> books;
    private HashMap<String, User> users;
    private Stack<Transaction> transactionHistory;
    // Waiting list per book id
    private HashMap<String, Queue<String>> waitingMap;
    private ArrayList<Transaction> allTransactions;
    private int transactionCounter;

    public LibrarySystem() {
        books = new HashMap<>();
        users = new HashMap<>();
        transactionHistory = new Stack<>();
        waitingMap = new HashMap<>();
        allTransactions = new ArrayList<>();
        transactionCounter = 1;
        initializeSampleData();
    }

    private void initializeSampleData() {
        addBook(new Book("B001", "The Great Gatsby", "F. Scott Fitzgerald", "Fiction"));
        addBook(new Book("B002", "To Kill a Mockingbird", "Harper Lee", "Fiction"));
        addBook(new Book("B003", "1984", "George Orwell", "Science Fiction"));
        addBook(new Book("B004", "Data Structures and Algorithms", "Michael T. Goodrich", "Computer Science"));
        addBook(new Book("B005", "Clean Code", "Robert C. Martin", "Programming"));

        addUser(new User("U001", "John Doe", "john@email.com", "1234567890"));
        addUser(new User("U002", "Jane Smith", "jane@email.com", "0987654321"));
        addUser(new User("U003", "Bob Johnson", "bob@email.com", "5555555555"));
    }

    // --- Book Operations ---
    public boolean addBook(Book book) {
        if (books.containsKey(book.getBookId())) return false;
        books.put(book.getBookId(), book);
        return true;
    }

    public Book searchBookById(String bookId) {
        return books.get(bookId);
    }

    public ArrayList<Book> searchBooksByTitle(String title) {
        ArrayList<Book> results = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) results.add(b);
        }
        return results;
    }

    public ArrayList<Book> searchBooksByAuthor(String author) {
        ArrayList<Book> results = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase())) results.add(b);
        }
        return results;
    }

    public ArrayList<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    public ArrayList<Book> getAvailableBooks() {
        ArrayList<Book> available = new ArrayList<>();
        for (Book b : books.values()) if (b.isAvailable()) available.add(b);
        return available;
    }

    // --- User Operations ---
    public boolean addUser(User user) {
        if (users.containsKey(user.getUserId())) return false;
        users.put(user.getUserId(), user);
        return true;
    }

    public User searchUser(String userId) {
        return users.get(userId);
    }

    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    // --- Issue / Return ---
    public String issueBook(String bookId, String userId) {
        Book book = books.get(bookId);
        User user = users.get(userId);

        if (book == null) return "Book not found!";
        if (user == null) return "User not found!";

        if (!book.isAvailable()) {
            // add to waiting list for this book
            waitingMap.putIfAbsent(bookId, new LinkedList<>());
            Queue<String> q = waitingMap.get(bookId);
            if (q.contains(userId)) return "You are already in the waiting list for this book.";
            q.add(userId);
            return "Book unavailable! You've been added to the waiting list.";
        }

        if (!user.canBorrowMore()) return "User has reached the maximum limit (3 books).";

        // Issue the book
        book.setAvailable(false);
        book.setIssuedTo(userId);
        book.setIssueDate(LocalDate.now());
        book.setReturnDate(LocalDate.now().plusDays(14));

        user.issueBook(bookId);

        Transaction t = new Transaction("T" + String.format("%04d", transactionCounter++),
                bookId, userId, book.getTitle(), user.getName(), "ISSUE");
        transactionHistory.push(t);
        allTransactions.add(t);

        return "Book issued successfully! Return by: " + book.getReturnDate();
    }

    public String returnBook(String bookId, String userId) {
        Book book = books.get(bookId);
        User user = users.get(userId);

        if (book == null) return "Book not found!";
        if (user == null) return "User not found!";
        if (book.isAvailable()) return "Book is not currently issued!";
        if (!userId.equals(book.getIssuedTo())) return "This book was not issued to this user!";

        LocalDate issueDate = book.getIssueDate();
        long daysLate = 0;
        if (issueDate != null) {
            daysLate = Math.max(0, LocalDate.now().toEpochDay() - issueDate.plusDays(14).toEpochDay());
        }

        // Return operations
        book.setAvailable(true);
        book.setIssuedTo(null);
        book.setIssueDate(null);
        book.setReturnDate(null);

        user.returnBook(bookId);

        Transaction t = new Transaction("T" + String.format("%04d", transactionCounter++),
                bookId, userId, book.getTitle(), user.getName(), "RETURN");
        transactionHistory.push(t);
        allTransactions.add(t);

        // If waiting list exists for this book, issue to next user
        Queue<String> q = waitingMap.get(bookId);
        if (q != null && !q.isEmpty()) {
            String nextUser = q.poll();
            // attempt to issue (this will check user limits etc.)
            String issueResult = issueBook(bookId, nextUser);
            // note: issueBook will create a transaction if successful
            // if waiting list became empty, remove entry
            if (q.isEmpty()) waitingMap.remove(bookId);
            // we won't override the return message; just notify console
            System.out.println("Auto-issue result for waiting user " + nextUser + ": " + issueResult);
        }

        if (daysLate > 0) {
            return "Book returned successfully! Fine: ₹" + (daysLate * 5) + " (₹5/day for " + daysLate + " days)";
        }
        return "Book returned successfully!";
    }

    // --- Transactions ---
    public ArrayList<Transaction> getAllTransactions() {
        return new ArrayList<>(allTransactions);
    }

    // --- Statistics ---
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        int totalBooks = books.size();
        int availableBooks = getAvailableBooks().size();
        int issuedBooks = totalBooks - availableBooks;
        stats.put("totalBooks", totalBooks);
        stats.put("availableBooks", availableBooks);
        stats.put("issuedBooks", issuedBooks);
        stats.put("totalUsers", users.size());
        stats.put("totalTransactions", allTransactions.size());
        return stats;
    }
}
