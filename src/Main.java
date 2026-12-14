
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BookDAO dao = new BookDAO();

        int choice = 0;

        do {

            System.out.println("\n================================");
            System.out.println("   LIBRARY MANAGEMENT SYSTEM");
            System.out.println("================================");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Book");
            System.out.println("6. Exit");
            System.out.println("================================");

            System.out.print("Enter Your Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Please Enter a Valid Number!");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:

                    System.out.print("Enter Book Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();

                    System.out.print("Enter Category: ");
                    String category = sc.nextLine();

                    System.out.print("Enter Quantity: ");
                    int quantity = sc.nextInt();
                    sc.nextLine();

                    if (quantity < 0) {
                        System.out.println("Quantity Cannot Be Negative!");
                        break;
                    }

                    Book book = new Book(name, author, category, quantity);

                    dao.addBook(book);

                    break;

                case 2:

                    dao.viewBooks();

                    break;

                case 3:

                    System.out.print("Enter Book ID to Update: ");
                    int updateId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter New Book Name: ");
                    String newName = sc.nextLine();

                    System.out.print("Enter New Author: ");
                    String newAuthor = sc.nextLine();

                    System.out.print("Enter New Category: ");
                    String newCategory = sc.nextLine();

                    System.out.print("Enter New Quantity: ");
                    int newQuantity = sc.nextInt();
                    sc.nextLine();

                    if (newQuantity < 0) {
                        System.out.println("Quantity Cannot Be Negative!");
                        break;
                    }

                    dao.updateBook(updateId, newName, newAuthor,
                                   newCategory, newQuantity);

                    break;

                case 4:

                    System.out.print("Enter Book ID to Delete: ");
                    int deleteId = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Are You Sure? (yes/no): ");
                    String confirm = sc.nextLine();

                    if (confirm.equalsIgnoreCase("yes")) {

                        dao.deleteBook(deleteId);

                    } else {

                        System.out.println("Delete Cancelled!");

                    }

                    break;

                case 5:

                    System.out.print("Enter Book Name or Author: ");
                    String keyword = sc.nextLine();

                    dao.searchBook(keyword);

                    break;

                case 6:

                    System.out.println("Thank You!");
                    System.out.println("Library Management System Closed.");

                    break;

                default:

                    System.out.println("Invalid Choice! Please Try Again.");
            }

        } while (choice != 6);

        sc.close();
    }
}
