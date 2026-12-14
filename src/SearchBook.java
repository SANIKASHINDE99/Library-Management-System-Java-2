
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SearchBook extends JFrame {

    JTextField searchField;
    JTable table;
    DefaultTableModel model;

    public SearchBook() {

        setTitle("Library Management - Search Books");
        setSize(950, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel heading = new JLabel(
            "SEARCH BOOKS", JLabel.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        searchField = new JTextField(25);

        JButton searchButton = new JButton("Search");
        JButton viewButton = new JButton("View All Books");
        JButton clearButton = new JButton("Clear");

        JPanel searchPanel = new JPanel(new FlowLayout());

        searchPanel.add(new JLabel("Enter Book Name / Author / Category:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(viewButton);
        searchPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        model = new DefaultTableModel(
            new String[]{
                "Book ID",
                "Book Name",
                "Author",
                "Category",
                "Quantity"
            }, 0
        );

        table = new JTable(model);
        table.setRowHeight(25);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(mainPanel);

        searchButton.addActionListener(e -> searchBooks());

        viewButton.addActionListener(e -> loadAllBooks());

        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadAllBooks();
        });

        searchField.addActionListener(e -> searchBooks());

        loadAllBooks();

        setVisible(true);
    }

    // SEARCH BOOKS
    private void searchBooks() {

        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please enter a search keyword."
            );
            return;
        }

        model.setRowCount(0);

        String sql =
            "SELECT book_id, book_name, author, category, quantity " +
            "FROM books WHERE book_name LIKE ? " +
            "OR author LIKE ? OR category LIKE ? " +
            "ORDER BY book_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String searchValue = "%" + keyword + "%";

            ps.setString(1, searchValue);
            ps.setString(2, searchValue);
            ps.setString(3, searchValue);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        rs.getString("book_name"),
                        rs.getString("author"),
                        rs.getString("category"),
                        rs.getInt("quantity")
                    });
                }

                if (model.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(
                        this, "No Books Found!"
                    );
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Search Error: " + e.getMessage()
            );
        }
    }

    // VIEW ALL BOOKS
    private void loadAllBooks() {

        model.setRowCount(0);

        String sql =
            "SELECT book_id, book_name, author, category, quantity " +
            "FROM books ORDER BY book_id DESC";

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

            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new SearchBook();
        });
    }
}

