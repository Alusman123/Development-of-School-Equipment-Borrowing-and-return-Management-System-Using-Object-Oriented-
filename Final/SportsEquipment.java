public class SportsEquipment extends Equipment {
    public SportsEquipment(String id, String name, int qty) { super(id, name, qty); }
    @Override public String getCategory() { return "Sports"; }
    @Override public int getMaxBorrowDays() { return 5; }
    @Override public double getFinePerDay() { return 10.0; }
}
