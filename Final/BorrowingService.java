import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


public class BorrowingService {
    private final Map<String, Equipment> equipmentMap = new LinkedHashMap<>();
    private final Map<String, Borrower> borrowerMap = new LinkedHashMap<>();
    private final List<BorrowRecord> records = new ArrayList<>();


    public void addEquipment(Equipment e) throws BorrowException {
        if (equipmentMap.containsKey(e.getId()))
            throw new BorrowException("Equipment ID already exists: " + e.getId());
        equipmentMap.put(e.getId(), e);
    }

    public Collection<Equipment> getAllEquipment() { return equipmentMap.values(); }

    public Equipment findEquipment(String id) throws BorrowException {
        Equipment e = equipmentMap.get(id.toUpperCase());
        if (e == null) throw new BorrowException("Equipment not found: " + id);
        return e;
    }


    public void registerBorrower(Borrower b) throws BorrowException {
        if (borrowerMap.containsKey(b.getId()))
            throw new BorrowException("Borrower ID already exists: " + b.getId());
        borrowerMap.put(b.getId(), b);
    }

    public Collection<Borrower> getAllBorrowers() { return borrowerMap.values(); }

    public Borrower findBorrower(String id) throws BorrowException {
        Borrower b = borrowerMap.get(id.toUpperCase());
        if (b == null) throw new BorrowException("Borrower not found: " + id);
        return b;
    }


    public BorrowRecord borrow(String borrowerId, String equipmentId, int qty, LocalDate date)
            throws BorrowException {
        Borrower borrower = findBorrower(borrowerId);
        Equipment equipment = findEquipment(equipmentId);

        if (qty <= 0) throw new BorrowException("Quantity must be at least 1.");
        if (qty > equipment.getAvailableQuantity())
            throw new BorrowException("Not enough stock. Available: " + equipment.getAvailableQuantity());

        int current = activeItemCount(borrower);
        if (current + qty > borrower.getMaxItems())
            throw new BorrowException(String.format("Limit exceeded. %s may hold %d items (currently %d).",
                    borrower.getName(), borrower.getMaxItems(), current));

        if (hasOverdue(borrower, date))
            throw new BorrowException(borrower.getName() + " has overdue items. Return them first.");

        equipment.decreaseStock(qty);
        BorrowRecord record = new BorrowRecord(borrower, equipment, qty, date);
        records.add(record);
        return record;
    }

    public BorrowRecord returnItem(int recordId, LocalDate date) throws BorrowException {
        BorrowRecord record = records.stream()
                .filter(r -> r.getRecordId() == recordId)
                .findFirst()
                .orElseThrow(() -> new BorrowException("Record not found: #" + recordId));
        if (record.isReturned()) throw new BorrowException("Record #" + recordId + " is already returned.");
        if (date.isBefore(record.getBorrowDate()))
            throw new BorrowException("Return date cannot be before the borrow date.");

        record.markReturned(date);
        record.getEquipment().increaseStock(record.getQuantity());
        return record;
    }

    public BorrowRecord findRecord(int recordId) throws BorrowException {
        return records.stream()
                .filter(r -> r.getRecordId() == recordId)
                .findFirst()
                .orElseThrow(() -> new BorrowException("Record not found: #" + recordId));
    }


    public List<BorrowRecord> getActiveRecords() {
        return records.stream().filter(r -> !r.isReturned()).collect(Collectors.toList());
    }

    public List<BorrowRecord> getOverdueRecords(LocalDate today) {
        return records.stream().filter(r -> r.isOverdue(today)).collect(Collectors.toList());
    }

    public List<BorrowRecord> getActiveRecordsOf(Borrower b) {
        return records.stream()
                .filter(r -> r.getBorrower() == b && !r.isReturned())
                .collect(Collectors.toList());
    }

    public List<BorrowRecord> getAllRecords() { return Collections.unmodifiableList(records); }

    
    private int activeItemCount(Borrower b) {
        return records.stream()
                .filter(r -> r.getBorrower() == b && !r.isReturned())
                .mapToInt(BorrowRecord::getQuantity).sum();
    }

    private boolean hasOverdue(Borrower b, LocalDate today) {
        return records.stream().anyMatch(r -> r.getBorrower() == b && r.isOverdue(today));
    }
}
