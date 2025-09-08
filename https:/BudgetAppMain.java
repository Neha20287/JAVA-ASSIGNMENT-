package j1;

import java.util.*;

public class BudgetAppMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        // Random User
        String[] randomNames = {"Ananya", "Rohan", "Priya", "Arjun", "Neha"};
        String randomName = randomNames[rand.nextInt(randomNames.length)];
        User user = new User(1, randomName, randomName.toLowerCase() + "@email.com", "INR");
        System.out.println("Welcome, " + user.getName() + "!");

        // BudgetService setup
        BudgetService service = new BudgetService(user);

        // Random Categories (ensuring uniqueness)
        String[] catNames = {"Food", "Travel", "Shopping", "Bills", "Entertainment"};
        List<String> used = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            String cat;
            do {
                cat = catNames[rand.nextInt(catNames.length)];
            } while (used.contains(cat));
            used.add(cat);

            double limit = (rand.nextInt(5) + 1) * 5000; // random 5000-25000
            service.addCategory(new Category(i + 1, cat, limit));
        }

        // Sample Data
        service.addIncome(20000, "Salary");
        service.addExpense(1, 3000, "Lunch");
        service.addExpense(2, 5000);
        service.addExpense(3, 4000, "Weekend shopping");

        // Console Menu
        while (true) {
            System.out.println("\nOptions: income | expense | report | top | exit");
            System.out.print("Enter: ");
            String cmd = sc.nextLine().trim().toLowerCase();

            if (cmd.equals("income")) {
                System.out.print("Amount: ");
                double amt = sc.nextDouble();
                sc.nextLine();
                System.out.print("Note: ");
                String note = sc.nextLine();
                service.addIncome(amt, note);
            } else if (cmd.equals("expense")) {
                System.out.print("Category ID: ");
                int cid = sc.nextInt();
                System.out.print("Amount: ");
                double amt = sc.nextDouble();
                sc.nextLine();
                System.out.print("Note (optional): ");
                String note = sc.nextLine();
                if (!note.isEmpty()) {
                    service.addExpense(cid, amt, note);
                } else {
                    service.addExpense(cid, amt);
                }
            } else if (cmd.equals("report")) {
                service.monthlyReport();
            } else if (cmd.equals("top")) {
                service.topSpending();
            } else if (cmd.equals("exit")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid command!");
            }
        }
        sc.close();
    }
}

// ================= CLASSES =================

// User class
class User {
    private int userId;
    private String name;
    private String email;
    private String currency;
    private List<String> profiles;

    public User(int userId, String name, String email, String currency) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.currency = currency;
        this.profiles = new ArrayList<>();
    }

    public String getName() { return name; }
}

// Category class
class Category {
    private int categoryId;
    private String name;
    private double monthlyLimit;
    private double spentSoFar;

    public Category(int categoryId, String name, double monthlyLimit) {
        this.categoryId = categoryId;
        this.name = name;
        this.monthlyLimit = monthlyLimit;
        this.spentSoFar = 0;
    }

    public void addExpense(double amount) { this.spentSoFar += amount; }

    public double getLimitRemaining() { return monthlyLimit - spentSoFar; } // overridden later
    public String getName() { return name; }
    public int getCategoryId() { return categoryId; }
    public double getSpentSoFar() { return spentSoFar; }
    public double getMonthlyLimit() { return monthlyLimit; }
}

// Transaction base class
class Transaction {
    protected int txnId;
    protected String type; // INCOME or EXPENSE
    protected double amount;
    protected Date date;
    protected Category category;
    protected String note;

    public Transaction(int txnId, String type, double amount, Category category, String note) {
        this.txnId = txnId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = new Date();
    }

    public double getAmount() { return amount; }
    public String getType() { return type; }
    public Category getCategory() { return category; }
}

// FixedExpense subclass
class FixedExpense extends Transaction {
    public FixedExpense(int txnId, double amount, Category category, String note) {
        super(txnId, "EXPENSE", amount, category, note);
    }
}

// VariableExpense subclass
class VariableExpense extends Transaction {
    public VariableExpense(int txnId, double amount, Category category, String note) {
        super(txnId, "EXPENSE", amount, category, note);
    }
}

// BudgetService class
class BudgetService {
    private User user;
    private List<Category> categories = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();
    private double totalIncome = 0;
    private int txnCounter = 1;

    public BudgetService(User user) { this.user = user; }

    public void addCategory(Category c) { categories.add(c); }

    public void addIncome(double amount, String note) {
        totalIncome += amount;
        transactions.add(new Transaction(txnCounter++, "INCOME", amount, null, note));
        System.out.println("Income added: " + amount);
    }

    // Overloaded addExpense methods
    public void addExpense(int catId, double amount) { addExpense(catId, amount, ""); }
    public void addExpense(int catId, double amount, String note) {
        Category c = findCategory(catId);
        if (c != null) {
            c.addExpense(amount);
            Transaction t = new VariableExpense(txnCounter++, amount, c, note);
            transactions.add(t);
            System.out.println("Expense added: " + amount + " in " + c.getName());
        } else {
            System.out.println("Invalid category!");
        }
    }

    private Category findCategory(int id) {
        for (Category c : categories) if (c.getCategoryId() == id) return c;
        return null;
    }

    public void monthlyReport() {
        System.out.println("\n--- Monthly Report ---");
        for (Category c : categories) {
            System.out.printf("Category %s | Spent: %.2f | Limit: %.2f | Remaining: %.2f\n",
                c.getName(), c.getSpentSoFar(), c.getMonthlyLimit(), c.getLimitRemaining());
        }
        double totalExpenses = transactions.stream()
                .filter(t -> t.getType().equals("EXPENSE"))
                .mapToDouble(Transaction::getAmount).sum();
        System.out.printf("Total Income: %.2f | Total Expenses: %.2f | Savings: %.2f\n",
                totalIncome, totalExpenses, totalIncome - totalExpenses);
    }

    public void topSpending() {
        System.out.println("\n--- Top Spending Categories ---");
        categories.stream()
                .sorted((a, b) -> Double.compare(b.getSpentSoFar(), a.getSpentSoFar()))
                .limit(3)
                .forEach(c -> System.out.printf("%s: %.2f\n", c.getName(), c.getSpentSoFar()));
    }
}
