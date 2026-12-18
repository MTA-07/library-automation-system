public class AcademicMember extends Member {
    private static final int MAX_BORROW_LIMIT = 5;

    public AcademicMember(String id, String name, String email) {
        super(id, name, email);
    }

    @Override
    public int getMaxBorrowLimit() {
        return MAX_BORROW_LIMIT;
    }

    @Override
    public String getMemberType() {
        return "ACADEMIC";
    }
}