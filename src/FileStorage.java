import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {
    private final Path filePath;

    public FileStorage(String fileName) {
        this.filePath = Path.of(fileName);
    }

    public List<Expense> loadExpenses() {
        List<Expense> expenses = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return expenses;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    expenses.add(Expense.fromCsvLine(line));
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not load all records safely: " + e.getMessage());
        }
        return expenses;
    }

    public void saveExpenses(List<Expense> expenses) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            for (Expense expense : expenses) {
                writer.write(expense.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save expenses: " + e.getMessage());
        }
    }
}
