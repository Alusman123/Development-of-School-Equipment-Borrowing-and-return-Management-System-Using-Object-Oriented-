public class ElectronicEquipment extends Equipment {
    public ElectronicEquipment(String id, String name, int qty) { super(id, name, qty); }
    @Override public String getCategory() { return "Electronic"; }
    @Override public int getMaxBorrowDays() { return 3; }
    @Override public double getFinePerDay() { return 20.0; }
}
