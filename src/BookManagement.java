
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BookManagement extends JFrame {

    JTextField nameField, authorField, categoryField;
    JTextField quantityField, searchField;

    JTable table;
    DefaultTableModel model;

    int selectedBookId = -1;

    public BookManagement() {

        setTitle("Library Management - Book Management");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("BOOK MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        // INPUT FIELDS
        nameField = new JTextField();
        authorField = new JTextField();
        categoryField = new JTextField();
        quantityField = new JTextField();
        searchField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Book Name:"));
        form.add(nameField);

        form.add(new JLabel("Author:"));
        form.add(authorField);

        form.add(new JLabel("Category:"));
        form.add(categoryField);

        form.add(new JLabel("Quantity:"));
        form.add(quantityField);

        // SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(10, 5));
        searchPanel.add(new JLabel("Search Book:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // BUTTONS
        JButton addButton = new JButton("Add Book");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton searchButton = new JButton("Search");
        JButton viewButton = new JButton("View All");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(searchButton);
        buttons.add(viewButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(heading);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(form);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(searchPanel);
        topPanel.add(buttons);

        // TABLE
        model = new DefaultTableModel(
            new String[]{"ID", "Book Name", "Author", "Category", "Quantity"}, 0
        );

        table = new JTable(model);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(mainPanel);

        // ADD BOOK
        addButton.addActionListener(e -> addBook());

        // UPDATE BOOK
        updateButton.addActionListener(e -> updateBook());

        // DELETE BOOK
        deleteButton.addActionListener(e -> deleteBook());

        // SEARCH BOOK
        searchButton.addActionListener(e -> searchBook());

        // VIEW ALL
        viewButton.addActionListener(e -> loadBooks());

        // CLEAR
        clearButton.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                selectedBookId = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
                );

                nameField.setText(model.getValueAt(row, 1).toString());
                authorField.setText(model.getValueAt(row, 2).toString());
                categoryField.setText(model.getValueAt(row, 3).toString());
                quantityField.setText(model.getValueAt(row, 4).toString());
            }
        });

        loadBooks();
        setVisible(true);
    }

    // ADD BOOK
    private void addBook() {

        String sql = "INSERT INTO books (book_name, author, category, quantity) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, authorField.getText().trim());
            ps.setString(3, categoryField.getText().trim());
            ps.setInt(4, Integer.parseInt(quantityField.getText().trim()));

            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Book Name");
                return;
            }

            if (Integer.parseInt(quantityField.getText().trim()) < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative");
                return;
            }

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book Added Successfully!");
            clearFields();
            loadBooks();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // VIEW ALL BOOKS
    private void loadBooks() {

        model.setRowCount(0);

        String sql = "SELECT * FROM books ORDER BY book_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("quantity")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // UPDATE BOOK
    private void updateBook() {

        if (selectedBookId == -1) {
            JOptionPane.showMessageDialog(this, "Select a Book First");
            return;
        }

        String sql = "UPDATE books SET book_name=?, author=?, category=?, quantity=? WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, authorField.getText().trim());
            ps.setString(3, categoryField.getText().trim());
            ps.setInt(4, Integer.parseInt(quantityField.getText().trim()));
            ps.setInt(5, selectedBookId);

            if (Integer.parseInt(quantityField.getText().trim()) < 0) {
                JOptionPane.showMessageDialog(this, "Quantity cannot be negative");
                return;
            }

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Book Updated Successfully!");
            clearFields();
            loadBooks();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // DELETE BOOK
    private void deleteBook() {

        if (selectedBookId == -1) {
            JOptionPane.showMessageDialog(this, "Select a Book First");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
            this, "Are you sure you want to delete this book?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            String sql = "DELETE FROM books WHERE book_id=?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, selectedBookId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Book Deleted Successfully!");
                clearFields();
                loadBooks();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    // SEARCH BOOK
    private void searchBook() {

        model.setRowCount(0);

        String sql = "SELECT * FROM books WHERE book_name LIKE ? OR author LIKE ? OR category LIKE ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String keyword = "%" + searchField.getText().trim() + "%";

            ps.setString(1, keyword);
            ps.setString(2, keyword);
            ps.setString(3, keyword);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("quantity")
                });
            }

            rs.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        nameField.setText("");
        authorField.setText("");
        categoryField.setText("");
        quantityField.setText("");
        searchField.setText("");

        selectedBookId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BookManagement());
    }
}
