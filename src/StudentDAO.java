
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // 1. ADD STUDENT
    public void addStudent(Student student) {

        String sql = "INSERT INTO students " +
        "(student_name, email, phone, course) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, student.getStudentName());
                ps.setString(2, student.getEmail());
                ps.setString(3, student.getPhone());
                ps.setString(4, student.getCourse());

                ps.executeUpdate();

                System.out.println("Student Added Successfully!");
            }

        } catch (Exception e) {
            System.out.println("Error Adding Student!");
            e.printStackTrace();
        }
    }

    // 2. VIEW ALL STUDENTS
    public List<Student> getAllStudents() {

        List<Student> list = new ArrayList<>();

        String sql = "SELECT * FROM students ORDER BY student_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return list;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Student student = new Student(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("course")
                    );

                    list.add(student);
                }
            }

        } catch (Exception e) {
            System.out.println("Error Viewing Students!");
            e.printStackTrace();
        }

        return list;
    }

    // 3. UPDATE STUDENT
    public void updateStudent(int id, String name,
                              String email, String phone,
                              String course) {

        String sql = "UPDATE students SET student_name=?, " +
        "email=?, phone=?, course=? WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setString(4, course);
                ps.setInt(5, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Student Updated Successfully!");
                } else {
                    System.out.println("Student ID Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Updating Student!");
            e.printStackTrace();
        }
    }

    // 4. DELETE STUDENT
    public void deleteStudent(int id) {

        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Student Deleted Successfully!");
                } else {
                    System.out.println("Student ID Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Deleting Student!");
            e.printStackTrace();
        }
    }

    // 5. SEARCH STUDENT
    public List<Student> searchStudent(String keyword) {

        List<Student> list = new ArrayList<>();

        String sql = "SELECT * FROM students " +
        "WHERE student_name LIKE ? OR email LIKE ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return list;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        Student student = new Student(
                            rs.getInt("student_id"),
                            rs.getString("student_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("course")
                        );

                        list.add(student);
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error Searching Student!");
            e.printStackTrace();
        }

        return list;
    }

    // 6. TOTAL STUDENTS FOR DASHBOARD
    public int getTotalStudents() {

        String sql = "SELECT COUNT(*) AS total FROM students";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return 0;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Getting Total Students!");
            e.printStackTrace();
        }

        return 0;
    }
}

