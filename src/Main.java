import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String DATA_FILE = "expenses.csv";
    private static final String USERS_FILE = "users.txt";
    private static final String BUDGET_FILE = "budget.txt";
    private static final String EXPORT_FILE = "expenses_export.csv";
    private static final String REPORT_FILE = "monthly_report.txt";

    public static void main(String[] args) {
        FileStorage storage = new FileStorage(DATA_FILE);
        ExpenseManager manager = new ExpenseManager(storage.loadExpenses());
        AuthService authService = new AuthService(USERS_FILE);
        BudgetService budgetService = new BudgetService(BUDGET_FILE);
        ReportService reportService = new ReportService();
        Scanner scanner = new Scanner(System.in);
        double monthlyBudget = budgetService.loadBudgetLimit();

        if (!login(scanner, authService)) {
            System.out.println("Too many failed attempts. Exiting.");
            scanner.close();
            return;
        }

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addExpense(scanner, manager, storage, monthlyBudget);
                    break;
                case "2":
                    viewAllExpenses(manager);
                    break;
                case "3":
                    deleteExpense(scanner, manager, storage);
                    break;
                case "4":
                    showSummary(manager);
                    break;
                case "5":
                    filterByDateRange(scanner, manager);
                    break;
                case "6":
                    filterByCategory(scanner, manager);
                    break;
                case "7":
                    searchByExactDate(scanner, manager);
                    break;
                case "8":
                    monthlyBudget = setMonthlyBudget(scanner, budgetService);
                    break;
                case "9":
                    exportData(manager, reportService);
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye. Your expenses are saved.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n===== Expense Tracker =====");
        System.out.println("1. Add Expense");
        System.out.println("2. View All Expenses");
        System.out.println("3. Delete Expense");
        System.out.println("4. Show Analysis");
        System.out.println("5. Filter by Date Range");
        System.out.println("6. Filter by Category");
        System.out.println("7. Search by Date");
        System.out.println("8. Set Monthly Budget");
        System.out.println("9. Export/Generate Reports");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static boolean login(Scanner scanner, AuthService authService) {
        System.out.println("=== Login Required ===");
        System.out.println("Default credentials: admin / admin123");
        for (int i = 1; i <= 3; i++) {
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();
            if (authService.login(username, password)) {
                System.out.println("Login successful.");
                return true;
            }
            System.out.println("Invalid credentials. Attempt " + i + " of 3.");
        }
        return false;
    }

    private static void addExpense(Scanner scanner, ExpenseManager manager, FileStorage storage, double monthlyBudget) {
        try {
            System.out.print("Enter date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Enter category (Food/Travel/Bills/etc.): ");
            String category = scanner.nextLine().trim();

            System.out.print("Enter amount: ");
            double amount = Double.parseDouble(scanner.nextLine().trim());
            if (amount <= 0) {
                System.out.println("Amount must be greater than 0.");
                return;
            }

            System.out.print("Enter note (optional): ");
            String note = scanner.nextLine().trim();

            Expense expense = new Expense(date, category, amount, note);
            manager.addExpense(expense);
            storage.saveExpenses(manager.getAllExpenses());
            System.out.println("Expense added successfully.");

            if (monthlyBudget > 0) {
                YearMonth currentMonth = YearMonth.from(date);
                double monthSpent = manager.getMonthlyTotal(currentMonth);
                if (monthSpent > monthlyBudget) {
                    System.out.printf("Budget Alert: %s spending (%.2f) exceeded budget (%.2f).%n",
                            currentMonth, monthSpent, monthlyBudget);
                }
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-mm-dd.");
        } catch (NumberFormatException e) {
            System.out.println("Invalid amount. Enter a numeric value.");
        }
    }

    private static void viewAllExpenses(ExpenseManager manager) {
        List<Expense> expenses = manager.getAllExpenses();
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        expenses.sort(Comparator.comparing(Expense::getDate).reversed());
        System.out.println("\n--- All Expenses ---");
        for (Expense expense : expenses) {
            System.out.println(expense);
        }
    }

    private static void deleteExpense(Scanner scanner, ExpenseManager manager, FileStorage storage) {
        System.out.print("Enter expense ID to delete: ");
        String id = scanner.nextLine().trim();
        boolean deleted = manager.deleteExpenseById(id);
        if (deleted) {
            storage.saveExpenses(manager.getAllExpenses());
            System.out.println("Expense deleted.");
        } else {
            System.out.println("No expense found with that ID.");
        }
    }

    private static void showSummary(ExpenseManager manager) {
        double total = manager.getTotalExpense();
        Map<String, Double> categoryTotals = manager.getCategoryWiseTotals();
        Map<YearMonth, Double> monthlyTotals = manager.getMonthlyTotals();

        System.out.printf("\nTotal Spent: %.2f%n", total);

        System.out.println("\nCategory-wise totals:");
        if (categoryTotals.isEmpty()) {
            System.out.println("No data yet.");
        } else {
            categoryTotals.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> System.out.printf("- %s: %.2f%n", entry.getKey(), entry.getValue()));
        }

        System.out.println("\nMonthly totals:");
        if (monthlyTotals.isEmpty()) {
            System.out.println("No data yet.");
        } else {
            monthlyTotals.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(entry -> System.out.printf("- %s: %.2f%n", entry.getKey(), entry.getValue()));

            // Basic console graph for month-wise spending.
            double max = monthlyTotals.values().stream().max(Double::compare).orElse(0.0);
            if (max > 0) {
                System.out.println("\nMonthly chart:");
                monthlyTotals.entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> {
                            int bars = (int) Math.round((entry.getValue() / max) * 30);
                            String bar = "#".repeat(Math.max(1, bars));
                            System.out.printf("%s | %s %.2f%n", entry.getKey(), bar, entry.getValue());
                        });
            }
        }
    }

    private static void filterByDateRange(Scanner scanner, ExpenseManager manager) {
        try {
            System.out.print("Start date (yyyy-mm-dd): ");
            LocalDate start = LocalDate.parse(scanner.nextLine().trim());
            System.out.print("End date (yyyy-mm-dd): ");
            LocalDate end = LocalDate.parse(scanner.nextLine().trim());

            if (start.isAfter(end)) {
                System.out.println("Start date cannot be after end date.");
                return;
            }

            List<Expense> filtered = manager.getExpensesByDateRange(start, end);
            if (filtered.isEmpty()) {
                System.out.println("No expenses in this range.");
                return;
            }

            filtered.sort(Comparator.comparing(Expense::getDate));
            System.out.println("\nExpenses in selected range:");
            for (Expense expense : filtered) {
                System.out.println(expense);
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-mm-dd.");
        }
    }

    private static void filterByCategory(Scanner scanner, ExpenseManager manager) {
        System.out.print("Enter category to filter: ");
        String category = scanner.nextLine().trim();
        List<Expense> filtered = manager.getExpensesByCategory(category);
        if (filtered.isEmpty()) {
            System.out.println("No expenses found for category: " + category);
            return;
        }
        filtered.sort(Comparator.comparing(Expense::getDate));
        System.out.println("\nExpenses in category: " + category);
        for (Expense expense : filtered) {
            System.out.println(expense);
        }
    }

    private static void searchByExactDate(Scanner scanner, ExpenseManager manager) {
        try {
            System.out.print("Enter date (yyyy-mm-dd): ");
            LocalDate date = LocalDate.parse(scanner.nextLine().trim());
            List<Expense> filtered = manager.getExpensesByDate(date);
            if (filtered.isEmpty()) {
                System.out.println("No expenses found on this date.");
                return;
            }
            filtered.sort(Comparator.comparing(Expense::getCategory));
            System.out.println("\nExpenses on " + date + ":");
            for (Expense expense : filtered) {
                System.out.println(expense);
            }
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use yyyy-mm-dd.");
        }
    }

    private static double setMonthlyBudget(Scanner scanner, BudgetService budgetService) {
        try {
            System.out.print("Enter monthly budget (0 to disable): ");
            double budget = Double.parseDouble(scanner.nextLine().trim());
            if (budget < 0) {
                System.out.println("Budget cannot be negative.");
                return budgetService.loadBudgetLimit();
            }
            budgetService.saveBudgetLimit(budget);
            System.out.printf("Monthly budget saved: %.2f%n", budget);
            return budget;
        } catch (NumberFormatException e) {
            System.out.println("Invalid budget amount.");
            return budgetService.loadBudgetLimit();
        }
    }

    private static void exportData(ExpenseManager manager, ReportService reportService) {
        reportService.exportExpensesCsv(manager.getAllExpenses(), EXPORT_FILE);
        reportService.generateMonthlyTextReport(manager, REPORT_FILE);
    }
}
