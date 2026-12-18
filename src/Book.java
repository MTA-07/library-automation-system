public class Book implements Borrowable {
    private final String id;
    private String title;
    private String author;
    private int publicationYear;
    private boolean available;
    private String borrowedByMemberId;

    
    public Book(String id, String title, String author, int publicationYear) {
        this(id, title, author, publicationYear, true, null);
    }

    
    public Book(String id, String title, String author, int publicationYear, boolean available, String borrowedByMemberId) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.available = available;
        this.borrowedByMemberId = borrowedByMemberId;
    }

    @Override
    public void borrowItem(String memberId) throws BookNotAvailableException {
        if (!available) {
            throw new BookNotAvailableException("Book '" + title + "' (ID: " + id + ") is already borrowed.");
        }
        this.available = false;
        this.borrowedByMemberId = memberId;
    }

    @Override
    public void returnItem() {
        this.available = true;
        this.borrowedByMemberId = null;
    }

    @Override
    public boolean isAvailable() {
        return available;
    }

    
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title != null && !title.trim().isEmpty()) {
            this.title = title.trim();
        }
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author != null && !author.trim().isEmpty()) {
            this.author = author.trim();
        }
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        if (publicationYear > 0) {
            this.publicationYear = publicationYear;
        }
    }

    public String getBorrowedByMemberId() {
        return borrowedByMemberId;
    }

    @Override
    public String toString() {
        String status = available ? "Available" : "Borrowed by Member " + borrowedByMemberId;
        return String.format("[%s] \"%s\" by %s (%d) - %s", id, title, author, publicationYear, status);
    }
}