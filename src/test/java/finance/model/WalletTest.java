package finance.model;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class WalletTest {

    @Test
    void newWalletIsEmpty() {
        Wallet w = new Wallet();
        assertEquals(0, w.getBalance(), 1e-9);
        assertEquals(0, w.totalIncome(), 1e-9);
        assertEquals(0, w.totalExpense(), 1e-9);
        assertTrue(w.getOperations().isEmpty());
        assertTrue(w.getBudgets().isEmpty());
    }

    @Test
    void addIncomeIncreasesBalance() {
        Wallet w = new Wallet();
        w.addIncome("Зарплата", 1000);
        assertEquals(1000, w.getBalance(), 1e-9);
        assertEquals(1000, w.totalIncome(), 1e-9);
        assertEquals(0, w.totalExpense(), 1e-9);
    }

    @Test
    void addExpenseDecreasesBalance() {
        Wallet w = new Wallet();
        w.addIncome("Зарплата", 1000);
        w.addExpense("Еда", 300);
        assertEquals(700, w.getBalance(), 1e-9);
        assertEquals(300, w.totalExpense(), 1e-9);
    }

    @Test
    void balanceCanGoNegative() {
        Wallet w = new Wallet();
        w.addExpense("Долг", 500);
        assertEquals(-500, w.getBalance(), 1e-9);
    }

    @Test
    void operationsAreStored() {
        Wallet w = new Wallet();
        w.addIncome("A", 10);
        w.addExpense("B", 5);
        assertEquals(2, w.getOperations().size());
        assertEquals(Operation.Type.INCOME,  w.getOperations().get(0).getType());
        assertEquals(Operation.Type.EXPENSE, w.getOperations().get(1).getType());
    }

    @Test
    void byCategoryIncome() {
        Wallet w = new Wallet();
        w.addIncome("Зарплата", 100);
        w.addIncome("Зарплата", 200);
        w.addIncome("Бонус", 50);
        Map<String, Double> m = w.byCategory(Operation.Type.INCOME);
        assertEquals(300, m.get("Зарплата"), 1e-9);
        assertEquals(50,  m.get("Бонус"), 1e-9);
    }

    @Test
    void byCategoryExpense() {
        Wallet w = new Wallet();
        w.addExpense("Еда", 100);
        w.addExpense("Еда", 200);
        w.addExpense("Такси", 150);
        Map<String, Double> m = w.byCategory(Operation.Type.EXPENSE);
        assertEquals(300, m.get("Еда"), 1e-9);
        assertEquals(150, m.get("Такси"), 1e-9);
    }

    @Test
    void expenseByCategoryReturnsZeroForUnknown() {
        Wallet w = new Wallet();
        assertEquals(0, w.expenseByCategory("Несуществующая"), 1e-9);
    }

    @Test
    void setBudgetOverridesPrevious() {
        Wallet w = new Wallet();
        w.setBudget("Еда", 100);
        w.setBudget("Еда", 200);
        assertEquals(200, w.getBudgets().get("Еда"), 1e-9);
    }

    @Test
    void clearResetsEverything() {
        Wallet w = new Wallet();
        w.addIncome("A", 100);
        w.addExpense("B", 50);
        w.setBudget("B", 200);
        w.clear();
        assertEquals(0, w.getBalance(), 1e-9);
        assertTrue(w.getOperations().isEmpty());
        assertTrue(w.getBudgets().isEmpty());
    }

    @Test
    void totalIncomeAndExpenseSumAll() {
        Wallet w = new Wallet();
        w.addIncome("A", 100);
        w.addIncome("B", 200);
        w.addExpense("C", 50);
        w.addExpense("D", 30);
        assertEquals(300, w.totalIncome(), 1e-9);
        assertEquals(80,  w.totalExpense(), 1e-9);
    }

    @Test
    void exampleFromTask() {
        Wallet w = new Wallet();
        w.addIncome("Зарплата", 20000);
        w.addIncome("Зарплата", 40000);
        w.addIncome("Бонус", 3000);
        w.addExpense("Еда", 300);
        w.addExpense("Еда", 500);
        w.addExpense("Развлечения", 3000);
        w.addExpense("Коммунальные услуги", 3000);
        w.addExpense("Такси", 1500);
        w.setBudget("Еда", 4000);
        w.setBudget("Развлечения", 3000);
        w.setBudget("Коммунальные услуги", 2500);

        assertEquals(63000, w.totalIncome(), 1e-9);
        assertEquals(8300,  w.totalExpense(), 1e-9);
        assertEquals(800,   w.expenseByCategory("Еда"), 1e-9);
        assertEquals(3200,  w.getBudgets().get("Еда") - w.expenseByCategory("Еда"), 1e-9);
        assertEquals(-500,  w.getBudgets().get("Коммунальные услуги") - w.expenseByCategory("Коммунальные услуги"), 1e-9);
    }
}