import java.util.ArrayList;
import java.util.List;

public abstract class Member {
    private final String id;
    private String name;
    private String email;
    private final List<String> borrowedBookIds;

    public Member(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.borrowedBookIds = new ArrayList<>();
    }

    
    public abstract int getMaxBorrowLimit();
    public abstract String getMemberType();

    public boolean canBorrow() {
        return borrowedBookIds.size() < getMaxBorrowLimit();
    }

    public void addBorrowedBook(String bookId) throws BorrowLimitExceededException {
        if (!canBorrow()) {
            throw new BorrowLimitExceededException(
                "Member '" + name + "' (" + getMemberType() + ") has reached the borrow limit of " + getMaxBorrowLimit() + " books."
            );
        }
        if (!borrowedBookIds.contains(bookId)) {
            borrowedBookIds.add(bookId);
        }
    }

    
    public void loadBorrowedBook(String bookId) {
        if (bookId != null && !bookId.trim().isEmpty() && !borrowedBookIds.contains(bookId)) {
            borrowedBookIds.add(bookId);
        }
    }

    public boolean removeBorrowedBook(String bookId) {
        return borrowedBookIds.remove(bookId);
    }

    
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<String> getBorrowedBookIds() {
        return new ArrayList<>(borrowedBookIds);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) | Email: %s | Borrowed: %d/%d",
                id, name, getMemberType(), email, borrowedBookIds.size(), getMaxBorrowLimit());
    }
}
