public class LabEquipment extends Equipment {
    public LabEquipment(String id, String name, int qty) { super(id, name, qty); }
    @Override public String getCategory() { return "Laboratory"; }
    @Override public int getMaxBorrowDays() { return 2; }
    @Override public double getFinePerDay() { return 30.0; }
}
