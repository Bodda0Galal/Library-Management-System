//Inheritance
public class Magazine extends LibraryItem {

    private static final double FEE_PER_DAY = 1.0;

    private int issueNumber;
    public int getIssueNumber() {
        return issueNumber;
    }
    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than 0.");
        }
        this.issueNumber = issueNumber;
    }
     public Magazine(String id, String title, int issueNumber) {
        super(id, title);
        setIssueNumber(issueNumber);
    }

    @Override
    public String getDetails() {
        return "[Magazine] " + getId() + " | " + getTitle()
                + " (Issue #" + issueNumber + ") | " + getStatusText();
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate <= 0 ? 0 : daysLate * FEE_PER_DAY;
    }
}
