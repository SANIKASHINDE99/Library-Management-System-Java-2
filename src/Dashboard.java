
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class Dashboard extends JFrame {

    Color darkBlue = new Color(25, 40, 65);
    Color background = new Color(245, 247, 250);

    int totalBooks = 0;
    int totalStudents = 0;
    int issuedBooks = 0;
    int availableBooks = 0;

    public Dashboard() {

        setTitle("Library Management System - Admin Dashboard");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        loadDashboardData();

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setBackground(darkBlue);
        sidebar.setPreferredSize(new Dimension(230, 750));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  LIBRARY PRO");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 23));
        logo.setBorder(BorderFactory.createEmptyBorder(30, 10, 35, 10));

        sidebar.add(logo);

        addMenuButton(sidebar, "Dashboard", "home");
        addMenuButton(sidebar, "Manage Books", "book");
        addMenuButton(sidebar, "Students", "users");
        addMenuButton(sidebar, "Issue Books", "issue");
        addMenuButton(sidebar, "Return Books", "return");
        addMenuButton(sidebar, "Search Books", "search");

        sidebar.add(Box.createVerticalGlue());

        addMenuButton(sidebar, "Logout", "logout");

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(background);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(darkBlue);

        JPanel welcomePanel = new JPanel();
        welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));
        welcomePanel.setBackground(Color.WHITE);

        JLabel welcome = new JLabel("Welcome, Admin!");
        welcome.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel date = new JLabel(LocalDate.now().toString());
        date.setForeground(Color.GRAY);

        welcomePanel.add(welcome);
        welcomePanel.add(date);

        header.add(title, BorderLayout.WEST);
        header.add(welcomePanel, BorderLayout.EAST);

        // CONTENT
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(background);
        content.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel summaryTitle = new JLabel("Library Overview");
        summaryTitle.setFont(new Font("Arial", Font.BOLD, 21));
        summaryTitle.setForeground(darkBlue);

        content.add(summaryTitle);
        content.add(Box.createVerticalStrut(20));

        // DASHBOARD CARDS
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(background);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        cards.add(createCard("Total Books", totalBooks,
                new Color(220, 235, 255)));

        cards.add(createCard("Total Students", totalStudents,
                new Color(220, 245, 230)));

        cards.add(createCard("Issued Books", issuedBooks,
                new Color(255, 238, 215)));

        cards.add(createCard("Available Books", availableBooks,
                new Color(235, 225, 255)));

        content.add(cards);
        content.add(Box.createVerticalStrut(30));

        // RECENT ISSUED BOOKS
        JLabel recentTitle = new JLabel("Recent Issued Books");
        recentTitle.setFont(new Font("Arial", Font.BOLD, 21));
        recentTitle.setForeground(darkBlue);

        content.add(recentTitle);
        content.add(Box.createVerticalStrut(15));

        String[] columns = {
            "Issue ID", "Student Name", "Book Name",
            "Issue Date", "Return Date", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));

        table.getTableHeader().setBackground(darkBlue);
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(900, 220));
        scrollPane.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 220));

        content.add(scrollPane);

        loadRecentIssuedBooks(model);

        JScrollPane contentScroll = new JScrollPane(content);
        contentScroll.setBorder(null);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(contentScroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // LOAD DASHBOARD DATA
    private void loadDashboardData() {

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                JOptionPane.showMessageDialog(this,
                        "Database connection failed!");
                return;
            }

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                    "SELECT COUNT(*) FROM students");

            if (rs.next()) {
                totalStudents = rs.getInt(1);
            }
            rs.close();

            rs = st.executeQuery(
                    "SELECT COUNT(*) FROM issued_books WHERE status='Issued'");

            if (rs.next()) {
                issuedBooks = rs.getInt(1);
            }
            rs.close();

            rs = st.executeQuery(
                    "SELECT COALESCE(SUM(quantity),0) FROM books");

            if (rs.next()) {
                availableBooks = rs.getInt(1);
            }
            rs.close();

            totalBooks = availableBooks + issuedBooks;

            st.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Dashboard Error: " + e.getMessage());
        }
    }

    // RECENT ISSUED BOOKS
    private void loadRecentIssuedBooks(DefaultTableModel model) {

        String sql =
                "SELECT i.issue_id, s.student_name, b.book_name, " +
                "i.issue_date, i.return_date, i.status " +
                "FROM issued_books i " +
                "JOIN students s ON i.student_id=s.student_id " +
                "JOIN books b ON i.book_id=b.book_id " +
                "ORDER BY i.issue_id DESC LIMIT 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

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
            JOptionPane.showMessageDialog(this,
                    "Recent Books Error: " + e.getMessage());
        }
    }

    // MENU BUTTONS
    private void addMenuButton(JPanel panel, String name, String iconName) {

        JButton button = new JButton(name, new MenuIcon(iconName));

        button.setMaximumSize(new Dimension(225, 50));
        button.setPreferredSize(new Dimension(225, 50));
        button.setForeground(Color.WHITE);
        button.setBackground(darkBlue);
        button.setFont(new Font("Arial", Font.PLAIN, 15));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(15);
        button.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 5));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(45, 65, 95));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(darkBlue);
            }
        });

        button.addActionListener(e -> {

            if (name.equals("Students")) {
                new StudentManagement();
            }
            else if (name.equals("Manage Books")) {
                new BookManagement();
            }
            else if (name.equals("Issue Books")) {
                new IssueBook();
            }
            else if (name.equals("Return Books")) {
                new ReturnBook();
            }
            else if (name.equals("Search Books")) {
                new SearchBook();
            }
            else if (name.equals("Dashboard")) {
                JOptionPane.showMessageDialog(this,
                        "You are already on Dashboard.");
            }
            else if (name.equals("Logout")) {

                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to logout?",
                        "Logout",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    dispose();
                    new Login();
                }
            }
        });

        panel.add(button);
    }

    // DASHBOARD CARD
    private JPanel createCard(String heading, int value, Color color) {

        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(color);

        card.setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        JLabel name = new JLabel(heading);
        name.setFont(new Font("Arial", Font.BOLD, 17));
        name.setForeground(darkBlue);

        JLabel number = new JLabel(String.valueOf(value));
        number.setFont(new Font("Arial", Font.BOLD, 30));
        number.setForeground(darkBlue);

        card.add(name);
        card.add(number);

        return card;
    }

    // CUSTOM ICON
    private static class MenuIcon implements Icon {

        private String type;

        MenuIcon(String type) {
            this.type = type;
        }

        public int getIconWidth() {
            return 22;
        }

        public int getIconHeight() {
            return 22;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));

            int a = x + 2;
            int b = y + 2;

            switch (type) {

                case "home":
                    g2.drawLine(a, b + 9, a + 9, b + 1);
                    g2.drawLine(a + 9, b + 1, a + 18, b + 9);
                    g2.drawRect(a + 3, b + 8, 12, 11);
                    break;

                case "book":
                    g2.drawRoundRect(a + 2, b + 1, 16, 18, 2, 2);
                    g2.drawLine(a + 10, b + 2, a + 10, b + 18);
                    break;

                case "users":
                    g2.drawOval(a + 6, b + 1, 8, 8);
                    g2.drawArc(a + 2, b + 9, 16, 12, 0, 180);
                    break;

                case "issue":
                    g2.drawRect(a + 2, b + 2, 12, 16);
                    g2.drawLine(a + 8, b + 5, a + 8, b + 14);
                    g2.drawLine(a + 4, b + 10, a + 8, b + 14);
                    g2.drawLine(a + 12, b + 10, a + 8, b + 14);
                    break;

                case "return":
                    g2.drawRect(a + 2, b + 2, 12, 16);
                    g2.drawLine(a + 5, b + 10, a + 8, b + 13);
                    g2.drawLine(a + 8, b + 13, a + 17, b + 4);
                    break;

                case "search":
                    g2.drawOval(a + 2, b + 1, 12, 12);
                    g2.drawLine(a + 13, b + 13, a + 20, b + 20);
                    break;

                case "logout":
                    g2.drawRect(a + 1, b + 2, 9, 16);
                    g2.drawLine(a + 7, b + 10, a + 19, b + 10);
                    g2.drawLine(a + 15, b + 6, a + 19, b + 10);
                    g2.drawLine(a + 15, b + 14, a + 19, b + 10);
                    break;
            }

            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login());
    }
}
