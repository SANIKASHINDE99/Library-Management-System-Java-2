
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentManagement extends JFrame {

    JTextField nameField, emailField, phoneField, courseField, searchField;
    JTable table;
    DefaultTableModel model;

    StudentDAO dao = new StudentDAO();
    int selectedStudentId = -1;

    public StudentManagement() {

        setTitle("Student Management System");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // HEADING
        JLabel heading = new JLabel("STUDENT MANAGEMENT", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));

        // INPUT FIELDS
        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();
        courseField = new JTextField();
        searchField = new JTextField();

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Student Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Course:"));
        formPanel.add(courseField);

        // SEARCH
        JPanel searchPanel = new JPanel(new BorderLayout(10, 5));
        searchPanel.add(new JLabel("Search Student:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        // BUTTONS
        JButton addButton = new JButton("Add Student");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton searchButton = new JButton("Search");
        JButton viewButton = new JButton("View All");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(searchButton);
        buttonPanel.add(viewButton);

        // TOP PANEL
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(heading);
        topPanel.add(Box.createVerticalStrut(20));
        topPanel.add(formPanel);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(searchPanel);
        topPanel.add(buttonPanel);

        // TABLE
        model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone", "Course"}, 0
        );

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        // MAIN LAYOUT
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // ADD STUDENT
        addButton.addActionListener(e -> {

            if (nameField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter Student Name");
                return;
            }

            Student student = new Student(
                0,
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                courseField.getText().trim()
            );

            dao.addStudent(student);

            JOptionPane.showMessageDialog(this, "Student Added Successfully!");

            clearFields();
            loadStudents();
        });

        // UPDATE STUDENT
        updateButton.addActionListener(e -> {

            if (selectedStudentId == -1) {
                JOptionPane.showMessageDialog(this, "Select a Student First");
                return;
            }

            dao.updateStudent(
                selectedStudentId,
                nameField.getText().trim(),
                emailField.getText().trim(),
                phoneField.getText().trim(),
                courseField.getText().trim()
            );

            JOptionPane.showMessageDialog(this, "Student Updated Successfully!");

            clearFields();
            loadStudents();
        });

        // DELETE STUDENT
        deleteButton.addActionListener(e -> {

            if (selectedStudentId == -1) {
                JOptionPane.showMessageDialog(this, "Select a Student First");
                return;
            }

            int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dao.deleteStudent(selectedStudentId);

                JOptionPane.showMessageDialog(this, "Student Deleted Successfully!");

                clearFields();
                loadStudents();
            }
        });

        // SEARCH STUDENT
        searchButton.addActionListener(e -> {

            model.setRowCount(0);

            List<Student> students =
                dao.searchStudent(searchField.getText().trim());

            displayStudents(students);
        });

        // VIEW ALL
        viewButton.addActionListener(e -> {
            searchField.setText("");
            loadStudents();
        });

        // CLEAR
        clearButton.addActionListener(e -> clearFields());

        // SELECT TABLE ROW
        table.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {

                int row = table.getSelectedRow();

                selectedStudentId = Integer.parseInt(
                    model.getValueAt(row, 0).toString()
                );

                nameField.setText(model.getValueAt(row, 1).toString());
                emailField.setText(model.getValueAt(row, 2).toString());
                phoneField.setText(model.getValueAt(row, 3).toString());
                courseField.setText(model.getValueAt(row, 4).toString());
            }
        });

        loadStudents();
        setVisible(true);
    }

    // LOAD STUDENTS
    private void loadStudents() {

        model.setRowCount(0);

        List<Student> students = dao.getAllStudents();

        displayStudents(students);
    }

    // DISPLAY STUDENTS
    private void displayStudents(List<Student> students) {

        for (Student s : students) {

            model.addRow(new Object[]{
                s.getStudentId(),
                s.getStudentName(),
                s.getEmail(),
                s.getPhone(),
                s.getCourse()
            });
        }
    }

    // CLEAR FIELDS
    private void clearFields() {

        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        courseField.setText("");
        searchField.setText("");

        selectedStudentId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new StudentManagement();
        });
    }
}
