import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Expense {
    private final String id;
    private LocalDate date;
    private String category;
    private double amount;
    private String note;

    public Expense(LocalDate date, String category, double amount, String note) {
        this(UUID.randomUUID().toString(), date, category, amount, note);
    }

    public Expense(String id, LocalDate date, String category, double amount, String note) {
        this.id = id;
        this.date = date;
        this.category = category;
        this.amount = amount;
        this.note = note == null ? "" : note;
    }

    public String getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String toCsvLine() {
        String safeCategory = category.replace(",", " ");
        String safeNote = note.replace(",", " ");
        return String.join(",", id, date.toString(), safeCategory, String.valueOf(amount), safeNote);
    }

    public static Expense fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Invalid expense record: " + line);
        }
        String id = parts[0];
        LocalDate date = LocalDate.parse(parts[1]);
        String category = parts[2];
        double amount = Double.parseDouble(parts[3]);
        String note = parts[4];
        return new Expense(id, date, category, amount, note);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return String.format("ID: %s | Date: %s | Category: %s | Amount: %.2f | Note: %s",
                id, date.format(formatter), category, amount, note);
    }
}
