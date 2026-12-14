
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReturnBook extends JFrame {

    JTable table;
    DefaultTableModel model;

    public ReturnBook() {

        setTitle("Library Management - Return Books");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel heading = new JLabel(
            "RETURN BOOKS", JLabel.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        model = new DefaultTableModel(
            new String[]{
                "Issue ID",
                "Student Name",
                "Book Name",
                "Issue Date",
                "Return Date",
                "Status"
            }, 0
        );

        table = new JTable(model);
        table.setRowHeight(25);

        JButton returnButton = new JButton("Return Selected Book");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttons = new JPanel();
        buttons.add(returnButton);
        buttons.add(refreshButton);

        mainPanel.add(heading, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);

        returnButton.addActionListener(e -> returnBook());
        refreshButton.addActionListener(e -> loadIssuedBooks());

        loadIssuedBooks();

        setVisible(true);
    }

    // LOAD ISSUED BOOKS
    private void loadIssuedBooks() {

        model.setRowCount(0);

        String sql =
            "SELECT i.issue_id, s.student_name, b.book_name, " +
            "i.issue_date, i.return_date, i.status " +
            "FROM issued_books i " +
            "INNER JOIN students s ON i.student_id = s.student_id " +
            "INNER JOIN books b ON i.book_id = b.book_id " +
            "ORDER BY i.issue_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("issue_id"),
                    rs.getString("student_name"),
                    rs.getString("book_name"),
                    rs.getDate("issue_date"),
                    rs.getDate("return_date"),
                    rs.getString("status")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Error: " + e.getMessage()
            );
        }
    }

    // RETURN SELECTED BOOK
    private void returnBook() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this, "Please select a book first."
            );
            return;
        }

        int issueId = Integer.parseInt(
            model.getValueAt(selectedRow, 0).toString()
        );

        String sql =
            "SELECT book_id, status FROM issued_books " +
            "WHERE issue_id = ? FOR UPDATE";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed."
                );
                return;
            }

            con.setAutoCommit(false);

            try {

                int bookId;
                String status;

                try (PreparedStatement ps =
                        con.prepareStatement(sql)) {

                    ps.setInt(1, issueId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new Exception(
                                "Issue record not found."
                            );
                        }

                        bookId = rs.getInt("book_id");
                        status = rs.getString("status");
                    }
                }

                if (!"Issued".equalsIgnoreCase(status)) {
                    throw new Exception(
                        "This book is already returned."
                    );
                }

                String updateIssue =
                    "UPDATE issued_books SET status = 'Returned' " +
                    "WHERE issue_id = ? AND status = 'Issued'";

                try (PreparedStatement ps =
                        con.prepareStatement(updateIssue)) {

                    ps.setInt(1, issueId);

                    if (ps.executeUpdate() == 0) {
                        throw new Exception(
                            "Book return failed."
                        );
                    }
                }

                String updateQuantity =
                    "UPDATE books SET quantity = quantity + 1 " +
                    "WHERE book_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(updateQuantity)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() == 0) {
                        throw new Exception(
                            "Book quantity could not be updated."
                        );
                    }
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this, "Book Returned Successfully!"
                );

                loadIssuedBooks();

            } catch (Exception e) {

                con.rollback();

                JOptionPane.showMessageDialog(
                    this, e.getMessage()
                );

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this, "Database Error: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new ReturnBook();
        });
    }
}
