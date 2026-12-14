

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.Scanner;

public class CreateAdmin {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter Admin Username: ");
            String username = sc.nextLine().trim();

            System.out.print("Enter Admin Password: ");
            char[] password = sc.nextLine().toCharArray();

            if (username.isEmpty() || password.length < 8) {
                System.out.println(
                    "Username required and password must be at least 8 characters."
                );
                return;
            }

            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            String sql =
                    "INSERT INTO admin (username, password) VALUES (?, ?)";

            try (Connection con = DBConnection.getConnection()) {

                if (con == null) {
                    System.out.println("Database connection failed.");
                    return;
                }

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setString(2, hashedPassword);

                    ps.executeUpdate();

                    System.out.println(
                        "Admin Account Created Successfully!"
                    );
                }
            }

            Arrays.fill(password, '\0');

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());

        } finally {
            sc.close();
        }
    }
}
