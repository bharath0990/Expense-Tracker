import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReportService {
    public void exportExpensesCsv(List<Expense> expenses, String fileName) {
        List<String> lines = new ArrayList<>();
        lines.add("id,date,category,amount,note");
        for (Expense expense : expenses) {
            lines.add(expense.toCsvLine());
        }

        try {
            Files.write(Path.of(fileName), lines);
            System.out.println("Exported to " + fileName + " (Excel-compatible CSV).");
        } catch (IOException e) {
            System.out.println("Could not export CSV: " + e.getMessage());
        }
    }

    public void generateMonthlyTextReport(ExpenseManager manager, String fileName) {
        Map<YearMonth, Double> monthlyTotals = manager.getMonthlyTotals();
        List<String> lines = new ArrayList<>();
        lines.add("Monthly Expense Summary");
        lines.add("=======================");

        if (monthlyTotals.isEmpty()) {
            lines.add("No data available.");
        } else {
            monthlyTotals.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> lines.add(entry.getKey() + " : " + String.format("%.2f", entry.getValue())));
        }

        try {
            Files.write(Path.of(fileName), lines);
            System.out.println("Report generated at " + fileName + ".");
        } catch (IOException e) {
            System.out.println("Could not write report file: " + e.getMessage());
        }
    }
}
