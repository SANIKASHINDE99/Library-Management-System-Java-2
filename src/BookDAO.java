
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BookDAO {

    // 1. ADD BOOK
    public void addBook(Book book) {

        String sql = "INSERT INTO books (book_name, author, category, quantity) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, book.getBookName());
                ps.setString(2, book.getAuthor());
                ps.setString(3, book.getCategory());
                ps.setInt(4, book.getQuantity());

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Book Added Successfully!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Adding Book!");
            e.printStackTrace();
        }
    }

    // 2. VIEW ALL BOOKS
    public void viewBooks() {

        String sql = "SELECT * FROM books ORDER BY book_id";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== ALL BOOKS =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("Book ID: " + rs.getInt("book_id"));
                    System.out.println("Book Name: " + rs.getString("book_name"));
                    System.out.println("Author: " + rs.getString("author"));
                    System.out.println("Category: " + rs.getString("category"));
                    System.out.println("Quantity: " + rs.getInt("quantity"));

                    System.out.println("----------------------");
                }

                if (!found) {
                    System.out.println("No Books Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Viewing Books!");
            e.printStackTrace();
        }
    }

    // 3. UPDATE BOOK
    public void updateBook(int id, String name, String author,
                           String category, int quantity) {

        String sql = "UPDATE books SET book_name=?, author=?, category=?, quantity=? WHERE book_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, author);
                ps.setString(3, category);
                ps.setInt(4, quantity);
                ps.setInt(5, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Book Updated Successfully!");
                } else {
                    System.out.println("Book ID Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Updating Book!");
            e.printStackTrace();
        }
    }

    // 4. DELETE BOOK
    public void deleteBook(int id) {

        String sql = "DELETE FROM books WHERE book_id=?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Book Deleted Successfully!");
                } else {
                    System.out.println("Book ID Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Deleting Book!");
            e.printStackTrace();
        }
    }

    // 5. SEARCH BOOK
    public void searchBook(String keyword) {

        String sql = "SELECT * FROM books WHERE book_name LIKE ? OR author LIKE ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return;

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    System.out.println("\n===== SEARCH RESULTS =====");

                    while (rs.next()) {

                        found = true;

                        System.out.println("Book ID: " + rs.getInt("book_id"));
                        System.out.println("Book Name: " + rs.getString("book_name"));
                        System.out.println("Author: " + rs.getString("author"));
                        System.out.println("Category: " + rs.getString("category"));
                        System.out.println("Quantity: " + rs.getInt("quantity"));

                        System.out.println("----------------------");
                    }

                    if (!found) {
                        System.out.println("No Matching Book Found!");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error Searching Book!");
            e.printStackTrace();
        }
    }

    // 6. DASHBOARD - GET TOTAL BOOKS
    public int getTotalBooks() {

        String sql = "SELECT COALESCE(SUM(quantity), 0) AS total FROM books";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) return 0;

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (Exception e) {
            System.out.println("Error Getting Total Books!");
            e.printStackTrace();
        }

        return 0;
    }

}
