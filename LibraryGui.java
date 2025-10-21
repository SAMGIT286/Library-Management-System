import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;


public class LibraryGui extends JFrame {
    private LibrarySystem library;
    private JTabbedPane tabbedPane;

    public LibraryGui() {
        library = new LibrarySystem();

        setTitle("Library Management System");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initializeUI();

        setVisible(true);
    }

    private void initializeUI() {
        tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Dashboard", null, createDashboardPanel(), "View Statistics");
        tabbedPane.addTab("Books", null, createBooksPanel(), "Manage Books");
        tabbedPane.addTab("Users", null, createUsersPanel(), "Manage Users");
        tabbedPane.addTab("Issue/Return", null, createIssueReturnPanel(), "Issue and Return Books");
        tabbedPane.addTab("Transactions", null, createTransactionsPanel(), "View Transaction History");

        add(tabbedPane);
    }

    // Dashboard
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Library Management System Dashboard", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        var stats = library.getStatistics();

        statsPanel.add(createStatCard("Total Books", String.valueOf(stats.get("totalBooks")), new Color(52, 152, 219)));
        statsPanel.add(createStatCard("Available Books", String.valueOf(stats.get("availableBooks")), new Color(46, 204, 113)));
        statsPanel.add(createStatCard("Issued Books", String.valueOf(stats.get("issuedBooks")), new Color(231, 76, 60)));
        statsPanel.add(createStatCard("Total Users", String.valueOf(stats.get("totalUsers")), new Color(155, 89, 182)));
        statsPanel.add(createStatCard("Total Transactions", String.valueOf(stats.get("totalTransactions")), new Color(241, 196, 15)));

        JButton refreshBtn = new JButton("Refresh Statistics");
        refreshBtn.setFont(new Font("Arial", Font.BOLD, 14));
        refreshBtn.addActionListener(e -> tabbedPane.setComponentAt(0, createDashboardPanel()));
        JPanel btnPanel = new JPanel();
        btnPanel.add(refreshBtn);
        statsPanel.add(btnPanel);

        panel.add(statsPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);

        JLabel valueLabel = new JLabel(value, JLabel.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // Books panel
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JComboBox<String> searchType = new JComboBox<>(new String[]{"Title", "Author", "ID"});
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        JButton addBookBtn = new JButton("Add Book");

        topPanel.add(new JLabel("Search by:"));
        topPanel.add(searchType);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(showAllBtn);
        topPanel.add(addBookBtn);

        String[] columns = {"Book ID", "Title", "Author", "Category", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        loadBooksToTable(model, library.getAllBooks());

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            if (query.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter search query!");
                return;
            }

            ArrayList<Book> results = new ArrayList<>();
            String type = (String) searchType.getSelectedItem();

            if ("Title".equals(type)) {
                results = library.searchBooksByTitle(query);
            } else if ("Author".equals(type)) {
                results = library.searchBooksByAuthor(query);
            } else {
                Book book = library.searchBookById(query);
                if (book != null) results.add(book);
            }

            loadBooksToTable(model, results);
        });

        showAllBtn.addActionListener(e -> loadBooksToTable(model, library.getAllBooks()));
        addBookBtn.addActionListener(e -> showAddBookDialog(model));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadBooksToTable(DefaultTableModel model, ArrayList<Book> books) {
        model.setRowCount(0);
        for (Book book : books) {
            model.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.isAvailable() ? "Available" : "Issued to " + book.getIssuedTo()
            });
        }
    }

    private void showAddBookDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog(this, "Add New Book", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        JTextField idField = new JTextField();
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JTextField categoryField = new JTextField();

        dialog.add(new JLabel("Book ID:"));
        dialog.add(idField);
        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);
        dialog.add(new JLabel("Author:"));
        dialog.add(authorField);
        dialog.add(new JLabel("Category:"));
        dialog.add(categoryField);

        JButton addBtn = new JButton("Add Book");
        JButton cancelBtn = new JButton("Cancel");

        addBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String category = categoryField.getText().trim();

            if (id.isEmpty() || title.isEmpty() || author.isEmpty() || category.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }

            Book book = new Book(id, title, author, category);
            if (library.addBook(book)) {
                JOptionPane.showMessageDialog(dialog, "Book added successfully!");
                loadBooksToTable(model, library.getAllBooks());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Book ID already exists!");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(addBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    // Users panel
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addUserBtn = new JButton("Add User");
        JButton showAllBtn = new JButton("Show All Users");
        topPanel.add(addUserBtn);
        topPanel.add(showAllBtn);

        String[] columns = {"User ID", "Name", "Email", "Phone", "Books Issued"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        loadUsersToTable(model, library.getAllUsers());

        addUserBtn.addActionListener(e -> showAddUserDialog(model));
        showAllBtn.addActionListener(e -> loadUsersToTable(model, library.getAllUsers()));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadUsersToTable(DefaultTableModel model, ArrayList<User> users) {
        model.setRowCount(0);
        for (User user : users) {
            model.addRow(new Object[]{
                    user.getUserId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getBooksIssued()
            });
        }
    }

    private void showAddUserDialog(DefaultTableModel model) {
        JDialog dialog = new JDialog(this, "Add New User", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));

        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        dialog.add(new JLabel("User ID:"));
        dialog.add(idField);
        dialog.add(new JLabel("Name:"));
        dialog.add(nameField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Phone:"));
        dialog.add(phoneField);

        JButton addBtn = new JButton("Add User");
        JButton cancelBtn = new JButton("Cancel");

        addBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required!");
                return;
            }

            User user = new User(id, name, email, phone);
            if (library.addUser(user)) {
                JOptionPane.showMessageDialog(dialog, "User added successfully!");
                loadUsersToTable(model, library.getAllUsers());
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "User ID already exists!");
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(addBtn);
        dialog.add(cancelBtn);
        dialog.setVisible(true);
    }

    // Issue / Return
    private JPanel createIssueReturnPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Issue Panel
        JPanel issuePanel = new JPanel(new BorderLayout());
        issuePanel.setBorder(BorderFactory.createTitledBorder("Issue Book"));

        JPanel issueForm = new JPanel(new GridLayout(4, 2, 10, 10));
        JTextField issueBookId = new JTextField();
        JTextField issueUserId = new JTextField();

        issueForm.add(new JLabel("Book ID:"));
        issueForm.add(issueBookId);
        issueForm.add(new JLabel("User ID:"));
        issueForm.add(issueUserId);

        JButton issueBtn = new JButton("Issue Book");
        JButton checkAvailabilityBtn = new JButton("Check Availability");

        issueBtn.addActionListener(e -> {
            String bookId = issueBookId.getText().trim();
            String userId = issueUserId.getText().trim();

            if (bookId.isEmpty() || userId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both Book ID and User ID!");
                return;
            }

            String result = library.issueBook(bookId, userId);
            JOptionPane.showMessageDialog(this, result);
        });

        checkAvailabilityBtn.addActionListener(e -> {
            String bookId = issueBookId.getText().trim();
            if (bookId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter Book ID!");
                return;
            }

            Book book = library.searchBookById(bookId);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "Book not found!");
            } else if (book.isAvailable()) {
                JOptionPane.showMessageDialog(this, "Book is available!");
            } else {
                JOptionPane.showMessageDialog(this, "Book is issued to: " + book.getIssuedTo());
            }
        });

        issueForm.add(issueBtn);
        issueForm.add(checkAvailabilityBtn);
        issuePanel.add(issueForm, BorderLayout.NORTH);

        // Return Panel
        JPanel returnPanel = new JPanel(new BorderLayout());
        returnPanel.setBorder(BorderFactory.createTitledBorder("Return Book"));

        JPanel returnForm = new JPanel(new GridLayout(3, 2, 10, 10));
        JTextField returnBookId = new JTextField();
        JTextField returnUserId = new JTextField();

        returnForm.add(new JLabel("Book ID:"));
        returnForm.add(returnBookId);
        returnForm.add(new JLabel("User ID:"));
        returnForm.add(returnUserId);

        JButton returnBtn = new JButton("Return Book");
        returnBtn.addActionListener(e -> {
            String bookId = returnBookId.getText().trim();
            String userId = returnUserId.getText().trim();

            if (bookId.isEmpty() || userId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both Book ID and User ID!");
                return;
            }

            String result = library.returnBook(bookId, userId);
            JOptionPane.showMessageDialog(this, result);
        });

        returnForm.add(returnBtn);
        returnPanel.add(returnForm, BorderLayout.NORTH);

        panel.add(issuePanel);
        panel.add(returnPanel);
        return panel;
    }

    // Transactions panel
    private JPanel createTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        String[] columns = {"Transaction ID", "Type", "Book ID", "User ID", "Date/Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        loadTransactionsToTable(model, library.getAllTransactions());
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private void loadTransactionsToTable(DefaultTableModel model, ArrayList<Transaction> transactions) {
        model.setRowCount(0);
        for (Transaction t : transactions) {
            model.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getType(),
                    t.getBookId(),
                    t.getUserId(),
                    t.getDateString()
            });
        }
    }

    // Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryGui::new);
    }
}
