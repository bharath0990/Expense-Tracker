import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ExpenseManager {
    private final List<Expense> expenses;

    public ExpenseManager() {
        this.expenses = new ArrayList<>();
    }

    public ExpenseManager(List<Expense> initialExpenses) {
        this.expenses = new ArrayList<>(initialExpenses);
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    public boolean deleteExpenseById(String id) {
        Iterator<Expense> iterator = expenses.iterator();
        while (iterator.hasNext()) {
            Expense expense = iterator.next();
            if (expense.getId().equals(id)) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public double getTotalExpense() {
        double total = 0.0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
        }
        return total;
    }

    public Map<String, Double> getCategoryWiseTotals() {
        Map<String, Double> categoryTotals = new HashMap<>();
        for (Expense expense : expenses) {
            String category = expense.getCategory();
            double current = categoryTotals.getOrDefault(category, 0.0);
            categoryTotals.put(category, current + expense.getAmount());
        }
        return categoryTotals;
    }

    public Map<YearMonth, Double> getMonthlyTotals() {
        Map<YearMonth, Double> monthlyTotals = new HashMap<>();
        for (Expense expense : expenses) {
            YearMonth month = YearMonth.from(expense.getDate());
            double current = monthlyTotals.getOrDefault(month, 0.0);
            monthlyTotals.put(month, current + expense.getAmount());
        }
        return monthlyTotals;
    }

    public List<Expense> getExpensesByDateRange(LocalDate start, LocalDate end) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : expenses) {
            LocalDate date = expense.getDate();
            if ((date.isEqual(start) || date.isAfter(start))
                    && (date.isEqual(end) || date.isBefore(end))) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    public List<Expense> getExpensesByCategory(String category) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getCategory().equalsIgnoreCase(category)) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    public List<Expense> getExpensesByDate(LocalDate targetDate) {
        List<Expense> filtered = new ArrayList<>();
        for (Expense expense : expenses) {
            if (expense.getDate().isEqual(targetDate)) {
                filtered.add(expense);
            }
        }
        return filtered;
    }

    public double getMonthlyTotal(YearMonth month) {
        double total = 0.0;
        for (Expense expense : expenses) {
            if (YearMonth.from(expense.getDate()).equals(month)) {
                total += expense.getAmount();
            }
        }
        return total;
    }
}
