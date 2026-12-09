public class Teacher extends Borrower {
    public Teacher(String id, String name) { super(id, name); }
    @Override public String getRole() { return "Teacher"; }
    @Override public int getMaxItems() { return 6; }
    @Override public int getExtraDays() { return 2; }
}
