
public class Book {

    private int bookId;
    private String bookName;
    private String author;
    private String category;
    private int quantity;

    public Book(String bookName, String author,
                String category, int quantity) {

        this.bookName = bookName;
        this.author = author;
        this.category = category;
        this.quantity = quantity;
    }

    public String getBookName() {
        return bookName;
    }

    public String getAuthor() {
        return author;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }
}
