
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class IssueBook extends JFrame {

    JTextField studentIdField, bookIdField;
    JTextField issueDateField, returnDateField;

    JTable table;
    DefaultTableModel model;

    public IssueBook() {

        setTitle("Library Management - Issue Books");
        setSize(1100, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        JLabel heading = new JLabel("ISSUE BOOKS", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        studentIdField = new JTextField();
        bookIdField = new JTextField();
        issueDateField = new JTextField();
        returnDateField = new JTextField();

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        form.add(new JLabel("Student ID:"));
        form.add(studentIdField);

        form.add(new JLabel("Book ID:"));
        form.add(bookIdField);

        form.add(new JLabel("Issue Date (YYYY-MM-DD):"));
        form.add(issueDateField);

        form.add(new JLabel("Return Date (YYYY-MM-DD):"));
        form.add(returnDateField);

        JButton issueButton = new JButton("Issue Book");
        JButton viewButton = new JButton("View Issued Books");
        JButton clearButton = new JButton("Clear");

        JPanel buttons = new JPanel(new FlowLayout());

        buttons.add(issueButton);
        buttons.add(viewButton);
        buttons.add(clearButton);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.add(heading);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(form);
        topPanel.add(buttons);

        // TABLE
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

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(mainPanel);

        issueButton.addActionListener(e -> issueBook());
        viewButton.addActionListener(e -> loadIssuedBooks());
        clearButton.addActionListener(e -> clearFields());

        loadIssuedBooks();

        setVisible(true);
    }

    // ISSUE BOOK
    private void issueBook() {

        if (studentIdField.getText().trim().isEmpty()
                || bookIdField.getText().trim().isEmpty()
                || issueDateField.getText().trim().isEmpty()
                || returnDateField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Please fill all fields."
            );
            return;
        }

        int studentId;
        int bookId;
        Date issueDate;
        Date returnDate;

        try {
            studentId = Integer.parseInt(
                studentIdField.getText().trim()
            );

            bookId = Integer.parseInt(
                bookIdField.getText().trim()
            );

            issueDate = Date.valueOf(
                issueDateField.getText().trim()
            );

            returnDate = Date.valueOf(
                returnDateField.getText().trim()
            );

            if (studentId <= 0 || bookId <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Enter valid IDs."
                );
                return;
            }

            if (!returnDate.after(issueDate)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Return Date must be after Issue Date."
                );
                return;
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Enter valid IDs and dates. Format: YYYY-MM-DD"
            );
            return;
        }

        String checkStudent =
            "SELECT student_id FROM students WHERE student_id = ?";

        String checkBook =
            "SELECT quantity FROM books WHERE book_id = ?";

        String insertIssue =
            "INSERT INTO issued_books " +
            "(student_id, book_id, issue_date, return_date, status) " +
            "VALUES (?, ?, ?, ?, 'Issued')";

        String updateQuantity =
            "UPDATE books SET quantity = quantity - 1 " +
            "WHERE book_id = ? AND quantity > 0";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(
                    this, "Database connection failed."
                );
                return;
            }

            con.setAutoCommit(false);

            try {

                // CHECK STUDENT
                try (PreparedStatement ps =
                        con.prepareStatement(checkStudent)) {

                    ps.setInt(1, studentId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new Exception(
                                "Student ID not found."
                            );
                        }
                    }
                }

                // CHECK BOOK
                try (PreparedStatement ps =
                        con.prepareStatement(checkBook)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new Exception(
                                "Book ID not found."
                            );
                        }

                        if (rs.getInt("quantity") <= 0) {
                            throw new Exception(
                                "Book is not available."
                            );
                        }
                    }
                }

                // REDUCE QUANTITY
                try (PreparedStatement ps =
                        con.prepareStatement(updateQuantity)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() == 0) {
                        throw new Exception(
                            "Book is not available."
                        );
                    }
                }

                // INSERT ISSUE RECORD
                try (PreparedStatement ps =
                        con.prepareStatement(insertIssue)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, bookId);
                    ps.setDate(3, issueDate);
                    ps.setDate(4, returnDate);

                    ps.executeUpdate();
                }

                con.commit();

                JOptionPane.showMessageDialog(
                    this, "Book Issued Successfully!"
                );

                clearFields();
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
                this,
                "Database Error: " + e.getMessage()
            );
        }
    }

    // VIEW ISSUED BOOKS WITH STUDENT NAME AND BOOK NAME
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
                this,
                "Error: " + e.getMessage()
            );
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        studentIdField.setText("");
        bookIdField.setText("");
        issueDateField.setText("");
        returnDateField.setText("");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new IssueBook();
        });
    }
}
