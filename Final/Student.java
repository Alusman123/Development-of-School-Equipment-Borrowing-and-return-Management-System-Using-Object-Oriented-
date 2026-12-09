public class Student extends Borrower {
    public Student(String id, String name) { super(id, name); }
    @Override public String getRole() { return "Student"; }
    @Override public int getMaxItems() { return 3; }
    @Override public int getExtraDays() { return 0; }
}
