//inheritance 
public class Book extends LibraryItem {

    private static final double FEE_PER_DAY = 2.0;
    private String author;
    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
    }
 public Book(String id, String title, String author) {
        super(id, title);
        setAuthor(author);
    }
    @Override
    public String getDetails() {
        return "[Book] " + getId() + " | " + getTitle()
                + " by " + author + " | " + getStatusText();
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate <= 0 ? 0 : daysLate * FEE_PER_DAY;
    }
}
