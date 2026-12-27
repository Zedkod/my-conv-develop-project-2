package finance.model;

import java.util.*;

/** Кошелёк: баланс, операции и бюджеты по категориям. */
public class Wallet {
    private double balance;
    private final List<Operation> operations = new ArrayList<>();
    private final Map<String, Double> budgets = new LinkedHashMap<>();

    public double getBalance()              { return balance; }
    public List<Operation> getOperations()  { return operations; }
    public Map<String, Double> getBudgets() { return budgets; }

    public void addIncome(String category, double amount) {
        operations.add(new Operation(Operation.Type.INCOME, category, amount));
        balance += amount;
    }

    public void addExpense(String category, double amount) {
        operations.add(new Operation(Operation.Type.EXPENSE, category, amount));
        balance -= amount;
    }

    public void setBudget(String category, double limit) { budgets.put(category, limit); }

    public double totalIncome()  { return sum(Operation.Type.INCOME); }
    public double totalExpense() { return sum(Operation.Type.EXPENSE); }

    private double sum(Operation.Type type) {
        double s = 0;
        for (Operation o : operations) if (o.getType() == type) s += o.getAmount();
        return s;
    }

    public Map<String, Double> byCategory(Operation.Type type) {
        Map<String, Double> map = new LinkedHashMap<>();
        for (Operation o : operations) {
            if (o.getType() == type) map.merge(o.getCategory(), o.getAmount(), Double::sum);
        }
        return map;
    }

    public double expenseByCategory(String category) {
        double s = 0;
        for (Operation o : operations) {
            if (o.getType() == Operation.Type.EXPENSE && o.getCategory().equals(category)) {
                s += o.getAmount();
            }
        }
        return s;
    }

    public void clear() {
        balance = 0;
        operations.clear();
        budgets.clear();
    }
}