public interface Borrowable {
    void borrowItem(String memberId) throws BookNotAvailableException;
    void returnItem();
    boolean isAvailable();
}