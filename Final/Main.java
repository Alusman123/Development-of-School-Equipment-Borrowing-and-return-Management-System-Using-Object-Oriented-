import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console user interface. */
public class Main {
    private static final Scanner in = new Scanner(System.in);
    private static final BorrowingService service = new BorrowingService();

    public static void main(String[] args) {
        loadSampleData();
        boolean running = true;
        while (running) {
            printMenu();
            switch (readLine("Choose an option: ")) {
                case "1": listEquipment(); break;
                case "2": addEquipment(); break;
                case "3": listBorrowers(); break;
                case "4": registerBorrower(); break;
                case "5": borrowEquipment(); break;
                case "6": returnEquipment(); break;
                case "7": printRecords("ACTIVE BORROWINGS", service.getActiveRecords()); break;
                case "8": printRecords("OVERDUE ITEMS", service.getOverdueRecords(LocalDate.now())); break;
                case "9": printRecords("FULL HISTORY", service.getAllRecords()); break;
                case "10": viewBorrowedDetails(); break;
                case "11": checkMyBorrowedItems(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n===== SCHOOL EQUIPMENT BORROWING & RETURN SYSTEM =====");
        System.out.println("1. View equipment      2. Add equipment");
        System.out.println("3. View borrowers      4. Register borrower");
        System.out.println("5. Borrow equipment    6. Return equipment");
        System.out.println("7. Active borrowings   8. Overdue items");
        System.out.println("9. Full history        10. Borrowed item details");
        System.out.println("11. Check my borrowed items   0. Exit");
        System.out.println("======================================================");
    }

    // ---------- Actions ----------
    private static void listEquipment() {
        System.out.println("\n--- EQUIPMENT INVENTORY ---");
        service.getAllEquipment().forEach(System.out::println);
    }

    private static void addEquipment() {
        try {
            String id = readLine("Equipment ID (e.g. E10): ").toUpperCase();
            String name = readLine("Name: ");
            int qty = readInt("Quantity: ");
            String type = readLine("Category [1=Electronic, 2=Sports, 3=Laboratory]: ");
            Equipment e;
            switch (type) {
                case "1": e = new ElectronicEquipment(id, name, qty); break;
                case "2": e = new SportsEquipment(id, name, qty); break;
                case "3": e = new LabEquipment(id, name, qty); break;
                default: System.out.println("Invalid category."); return;
            }
            service.addEquipment(e);
            System.out.println("Equipment added.");
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static void listBorrowers() {
        System.out.println("\n--- REGISTERED BORROWERS ---");
        service.getAllBorrowers().forEach(System.out::println);
    }

    private static void registerBorrower() {
        try {
            String id = readLine("Borrower ID (e.g. S10 / T10): ").toUpperCase();
            String name = readLine("Full name: ");
            String type = readLine("Role [1=Student, 2=Teacher]: ");
            Borrower b;
            switch (type) {
                case "1": b = new Student(id, name); break;
                case "2": b = new Teacher(id, name); break;
                default: System.out.println("Invalid role."); return;
            }
            service.registerBorrower(b);
            System.out.println("Borrower registered.");
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static void borrowEquipment() {
        try {
            listBorrowers();
            String bid = readLine("Borrower ID: ");
            listEquipment();
            String eid = readLine("Equipment ID: ");
            int qty = readInt("Quantity: ");
            BorrowRecord r = service.borrow(bid, eid, qty, LocalDate.now());
            System.out.println("Success! Record #" + r.getRecordId() + " | Due date: " + r.getDueDate());
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static void returnEquipment() {
        try {
            printRecords("ACTIVE BORROWINGS", service.getActiveRecords());
            int id = readInt("Record number to return: ");
            String d = readLine("Return date (yyyy-mm-dd, blank = today): ");
            LocalDate date = d.isEmpty() ? LocalDate.now() : LocalDate.parse(d);
            BorrowRecord r = service.returnItem(id, date);
            System.out.println("Returned successfully.");
            if (r.getFine() > 0) System.out.printf("LATE! Fine to pay: PHP %.2f%n", r.getFine());
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        } catch (DateTimeParseException ex) {
            System.out.println("Error: invalid date format. Use yyyy-mm-dd.");
        }
    }

    private static void checkMyBorrowedItems() {
        try {
            String id = readLine("Enter your Borrower ID: ");
            Borrower b = service.findBorrower(id);
            List<BorrowRecord> mine = service.getActiveRecordsOf(b);
            LocalDate today = LocalDate.now();

            System.out.println("\n--- ITEMS BORROWED BY " + b.getName().toUpperCase()
                    + " (" + b.getRole() + ") ---");
            if (mine.isEmpty()) {
                System.out.println("You have no borrowed items.");
                return;
            }

            int totalItems = 0;
            double totalFine = 0;
            int overdueCount = 0;
            for (BorrowRecord r : mine) {
                totalItems += r.getQuantity();
                String status;
                if (r.isOverdue(today)) {
                    overdueCount++;
                    totalFine += r.getAccruedFine(today);
                    status = "OVERDUE";
                } else {
                    status = "due " + r.getDueDate();
                }
                System.out.printf("#%d  %-20s x%d  borrowed %s  [%s]%n",
                        r.getRecordId(), r.getEquipment().getName(), r.getQuantity(),
                        r.getBorrowDate(), status);
            }
            System.out.println("-------------------------------------------");
            System.out.printf("Items held     : %d of %d allowed%n", totalItems, b.getMaxItems());
            System.out.printf("Overdue items  : %d%n", overdueCount);
            if (totalFine > 0) System.out.printf("Fine so far    : PHP %.2f%n", totalFine);
            if (overdueCount > 0) System.out.println("Please return overdue items before borrowing again.");
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static void viewBorrowedDetails() {
        List<BorrowRecord> active = service.getActiveRecords();
        printRecords("ACTIVE BORROWINGS", active);
        if (active.isEmpty()) return;
        try {
            int id = readInt("Enter record number to view details: ");
            BorrowRecord r = service.findRecord(id);
            System.out.println("\n--- BORROWED ITEM DETAILS ---");
            System.out.print(r.getDetails(LocalDate.now()));
        } catch (BorrowException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }

    private static void printRecords(String title, List<BorrowRecord> list) {
        System.out.println("\n--- " + title + " ---");
        if (list.isEmpty()) System.out.println("(none)");
        else list.forEach(System.out::println);
    }

    // ---------- Input helpers ----------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "0";
    }

    private static int readInt(String prompt) {
        while (true) {
            try { return Integer.parseInt(readLine(prompt)); }
            catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }

    private static void loadSampleData() {
        try {
            service.addEquipment(new ElectronicEquipment("E01", "Laptop", 5));
            service.addEquipment(new ElectronicEquipment("E02", "Projector", 2));
            service.addEquipment(new SportsEquipment("E03", "Basketball", 6));
            service.addEquipment(new SportsEquipment("E04", "Badminton Racket", 8));
            service.addEquipment(new LabEquipment("E05", "Microscope", 4));
            service.registerBorrower(new Student("S01", "Juan Dela Cruz"));
            service.registerBorrower(new Student("S02", "Maria Santos"));
            service.registerBorrower(new Teacher("T01", "Mr. Reyes"));
        } catch (BorrowException e) {
            System.out.println("Sample data error: " + e.getMessage());
        }
    }
}