import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One borrowing transaction. */
public class BorrowRecord {
    private static int counter = 1000;

    private final int recordId;
    private final Borrower borrower;
    private final Equipment equipment;
    private final int quantity;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private double fine;

    public BorrowRecord(Borrower borrower, Equipment equipment, int quantity, LocalDate borrowDate) {
        this.recordId = ++counter;
        this.borrower = borrower;
        this.equipment = equipment;
        this.quantity = quantity;
        this.borrowDate = borrowDate;
        this.dueDate = borrowDate.plusDays(equipment.getMaxBorrowDays() + borrower.getExtraDays());
    }

    public boolean isReturned() { return returnDate != null; }

    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    /** Marks the record as returned and computes the fine (if late). */
    public void markReturned(LocalDate date) {
        this.returnDate = date;
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueDate, date));
        this.fine = daysLate * equipment.getFinePerDay() * quantity;
    }

    public int getRecordId() { return recordId; }
    public Borrower getBorrower() { return borrower; }
    public Equipment getEquipment() { return equipment; }
    public int getQuantity() { return quantity; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFine() { return fine; }

    /** Fine that has built up so far for an unreturned, overdue item. */
    public double getAccruedFine(LocalDate today) {
        if (!isOverdue(today)) return 0;
        return ChronoUnit.DAYS.between(dueDate, today) * equipment.getFinePerDay() * quantity;
    }

    /** Multi-line detailed description of this transaction. */
    public String getDetails(LocalDate today) {
        StringBuilder sb = new StringBuilder();
        sb.append("Record No.     : #").append(recordId).append("\n");
        sb.append("Borrower       : ").append(borrower.getName())
          .append(" (").append(borrower.getId()).append(", ").append(borrower.getRole()).append(")\n");
        sb.append("Equipment      : ").append(equipment.getName())
          .append(" (").append(equipment.getId()).append(", ").append(equipment.getCategory()).append(")\n");
        sb.append("Quantity       : ").append(quantity).append("\n");
        sb.append("Date borrowed  : ").append(borrowDate).append("\n");
        sb.append("Due date       : ").append(dueDate).append("\n");
        if (isReturned()) {
            sb.append("Status         : RETURNED on ").append(returnDate).append("\n");
            sb.append(String.format("Fine paid/owed : PHP %.2f%n", fine));
        } else if (isOverdue(today)) {
            long late = ChronoUnit.DAYS.between(dueDate, today);
            sb.append("Status         : OVERDUE by ").append(late).append(" day(s)\n");
            sb.append(String.format("Fine so far    : PHP %.2f (PHP %.2f/day x %d item(s))%n",
                    getAccruedFine(today), equipment.getFinePerDay(), quantity));
        } else {
            long left = ChronoUnit.DAYS.between(today, dueDate);
            sb.append("Status         : BORROWED (").append(left).append(" day(s) left)\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        String status = isReturned() ? "Returned " + returnDate : "BORROWED";
        return String.format("#%d | %-14s | %-20s x%d | borrowed %s | due %s | %s%s",
                recordId, borrower.getName(), equipment.getName(), quantity,
                borrowDate, dueDate, status,
                fine > 0 ? String.format(" | FINE PHP %.2f", fine) : "");
    }
}
