# 💰 Expense Tracker (Console-Based Java Application)

An **Expense Tracker** is a simple but powerful console-based Java application that helps users **record, manage, and analyze daily spending**.

This project is excellent for practice because it covers:

- Core Java (OOP)
- Collections (`ArrayList`, `HashMap`)
- File handling
- Real-world business logic

---

## 📌 1. Objective

The main goals are:

- Track daily expenses
- Categorize spending (Food, Travel, Bills, etc.)
- View reports (daily/monthly)
- Save data permanently

---

## 🧱 2. Features

### 🔹 Basic Features

- Add expense (amount, category, date, note)
- View all expenses
- Delete expense
- Total spending calculation

### 🔹 Intermediate Features

- Filter by category
- Monthly summary
- Search by date
- Date range filter
- Store data in files (CSV/TXT)

### 🔹 Advanced Features

- Budget limit alert
- Graph/report generation (console chart + text report)
- User login system
- Export to Excel-compatible CSV

---

## 🧩 3. System Design (Structure)

### 🏗️ Main Classes

- `Expense`: Expense model (id, category, amount, date, note)
- `ExpenseManager`: Business operations (add, delete, filter, totals, summaries)
- `FileStorage`: Persist and load expenses from `expenses.csv`
- `AuthService`: Login using `users.txt`
- `BudgetService`: Save/load monthly budget from `budget.txt`
- `ReportService`: Export CSV and generate monthly text report
- `Main`: Menu-driven console entrypoint

### 📁 Project Structure

```text
src/
  Main.java
  Expense.java
  ExpenseManager.java
  FileStorage.java
  AuthService.java
  BudgetService.java
  ReportService.java
```

---

## 🔄 4. Workflow

1. Start the program
2. Login prompt appears (default user provided)
3. Menu is shown
4. User selects action (add/view/delete/filter/report/export/budget)
5. Data is saved and can be reloaded on next run

### Current Menu

```text
1. Add Expense
2. View All Expenses
3. Delete Expense
4. Show Analysis
5. Filter by Date Range
6. Filter by Category
7. Search by Date
8. Set Monthly Budget
9. Export/Generate Reports
0. Exit
```

---

## 💻 5. Run Instructions (PowerShell)

From project root:

```powershell
mkdir out -ErrorAction SilentlyContinue
javac -d out src\*.java
java -cp out Main
```

---

## 📁 6. Data Files

- `expenses.csv`: stores expenses permanently
- `users.txt`: login credentials (`admin,admin123` by default)
- `budget.txt`: monthly budget limit
- `expenses_export.csv`: Excel-compatible export output
- `monthly_report.txt`: generated monthly report

---

## 🧠 7. Concepts Used

- OOP (classes, objects, encapsulation)
- Collections (`ArrayList`, `HashMap`)
- Loops and conditions
- File handling (`java.nio.file`)
- User input (`Scanner`)
- Iterator-safe deletion

---

## 🚀 8. Future Improvements

- Use password hashing for safer login
- Add multi-user expense isolation
- Export to real `.xlsx` (Apache POI)
- Add JavaFX GUI
- Build a Spring Boot web version
- Add AI-based expense prediction

---

## 🎯 Final Tip

For resume impact, keep these highlighted:

- File handling + persistence
- Category filtering + date filters
- Monthly analytics/report export
- Budget alert logic
