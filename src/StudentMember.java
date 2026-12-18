public class StudentMember extends Member {
    private static final int MAX_BORROW_LIMIT = 3;

    public StudentMember(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public int getMaxBorrowLimit() {
        return MAX_BORROW_LIMIT;
    }

    @Override
    public String getMemberType() {
        return "STUDENT";
    }
}