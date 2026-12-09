public abstract class Borrower {
    private final String id;
    private final String name;

    protected Borrower(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract String getRole();
    public abstract int getMaxItems();      // max items borrowed at the same time
    public abstract int getExtraDays();     // bonus days added to the equipment limit

    public String getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return String.format("%-6s %-20s %-8s (max %d items, +%d extra days)",
                id, name, getRole(), getMaxItems(), getExtraDays());
    }
}
