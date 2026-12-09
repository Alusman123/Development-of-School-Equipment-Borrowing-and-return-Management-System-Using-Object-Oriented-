public abstract class Equipment {
    private final String id;
    private final String name;
    private final int totalQuantity;
    private int availableQuantity;

    protected Equipment(String id, String name, int totalQuantity) {
        this.id = id;
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.availableQuantity = totalQuantity;
    }

    // Polymorphic behaviour: each category defines its own rules
    public abstract String getCategory();
    public abstract int getMaxBorrowDays();
    public abstract double getFinePerDay();

    public void decreaseStock(int qty) { availableQuantity -= qty; }
    public void increaseStock(int qty) { availableQuantity += qty; }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getTotalQuantity() { return totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }

    @Override
    public String toString() {
        return String.format("%-6s %-22s %-11s %2d/%-2d available  (max %d days, fine PHP %.2f/day)",
                id, name, getCategory(), availableQuantity, totalQuantity,
                getMaxBorrowDays(), getFinePerDay());
    }
}
