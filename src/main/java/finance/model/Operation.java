package finance.model;

/** Одна операция: доход или расход по категории. */
public class Operation {
    public enum Type { INCOME, EXPENSE }

    private final Type type;
    private final String category;
    private final double amount;

    public Operation(Type type, String category, double amount) {
        this.type = type;
        this.category = category;
        this.amount = amount;
    }

    public Type getType()      { return type; }
    public String getCategory(){ return category; }
    public double getAmount()  { return amount; }
}