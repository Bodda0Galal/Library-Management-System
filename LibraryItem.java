
public abstract class LibraryItem {

    // ENCAPSULATION: علشان نخلي الخصائص private ونستخدم getters و setters للتحكم في الوصول إليها
    private String id;
    private String title;
    private boolean borrowed;
    private String borrowerName;

    public LibraryItem(String id, String title) {
        setId(id);
        setTitle(title);
        this.borrowed = false;
        this.borrowerName = "";
    }

    // ---تطبيق مفهوم الـ Polymorphism علشان نقدر نستخدم نفس الدالة في كل الأصناف الفرعية (Book, Magazine, DVD) ونعمل Override لكل صنف حسب احتياجاته
    public abstract String getDetails();

    public abstract double calculateLateFee(int daysLate);

    // ---- علشان نقدر نستخدم نفس الدالة في كل الأصناف الفرعية ----
    public void borrow(String borrowerName) {
        this.borrowed = true;
        this.borrowerName = borrowerName;
    }

    public void giveBack() {
        this.borrowed = false;
        this.borrowerName = "";
    }

    protected String getStatusText() {
        return borrowed ? "Borrowed by " + borrowerName : "Available";
    }

    // ---- Getters / Setters بقواعد----
    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID cannot be empty.");
        }
        this.id = id.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }
    //================================================================================

    public boolean isBorrowed() {
        return borrowed;
    }

    public String getBorrowerName() {
        return borrowerName;
    }
}
