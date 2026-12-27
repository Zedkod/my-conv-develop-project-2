package finance.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OperationTest {

    @Test
    void getters() {
        Operation op = new Operation(Operation.Type.EXPENSE, "Еда", 100);
        assertEquals(Operation.Type.EXPENSE, op.getType());
        assertEquals("Еда", op.getCategory());
        assertEquals(100, op.getAmount(), 1e-9);
    }

    @Test
    void incomeType() {
        Operation op = new Operation(Operation.Type.INCOME, "Бонус", 50);
        assertEquals(Operation.Type.INCOME, op.getType());
    }
}