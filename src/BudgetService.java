import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BudgetService {
    private final Path budgetFile;

    public BudgetService(String fileName) {
        this.budgetFile = Path.of(fileName);
    }

    public double loadBudgetLimit() {
        if (!Files.exists(budgetFile)) {
            return 0.0;
        }
        try {
            String text = Files.readString(budgetFile).trim();
            if (text.isEmpty()) {
                return 0.0;
            }
            return Double.parseDouble(text);
        } catch (IOException | NumberFormatException e) {
            System.out.println("Could not read budget file: " + e.getMessage());
            return 0.0;
        }
    }

    public void saveBudgetLimit(double budget) {
        try {
            Files.writeString(budgetFile, String.valueOf(budget));
        } catch (IOException e) {
            System.out.println("Could not save budget file: " + e.getMessage());
        }
    }
}
