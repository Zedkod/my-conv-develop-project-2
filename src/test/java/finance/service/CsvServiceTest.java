package finance.service;

import finance.model.Wallet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CsvServiceTest {

    @TempDir Path tempDir;

    @Test
    void exportCreatesFileWithHeader() throws IOException {
        Wallet w = new Wallet();
        w.addIncome("Зарплата", 1000);
        Path file = tempDir.resolve("wallet.csv");
        new CsvService().export(w, file);

        assertTrue(Files.exists(file));
        var lines = Files.readAllLines(file);
        assertFalse(lines.isEmpty());
        assertEquals("type,category,amount", lines.get(0));
    }

    @Test
    void roundTripPreservesData() throws IOException {
        Wallet original = new Wallet();
        original.addIncome("Зарплата", 5000);
        original.addExpense("Еда", 300);
        original.setBudget("Еда", 1000);

        Path file = tempDir.resolve("wallet.csv");
        CsvService csv = new CsvService();
        csv.export(original, file);

        Wallet restored = new Wallet();
        csv.importFrom(restored, file);

        assertEquals(original.getBalance(),     restored.getBalance(),     1e-9);
        assertEquals(original.totalIncome(),    restored.totalIncome(),    1e-9);
        assertEquals(original.totalExpense(),   restored.totalExpense(),   1e-9);
        assertEquals(original.getBudgets(),     restored.getBudgets());
    }

    @Test
    void importNonexistentFileThrows() {
        Wallet w = new Wallet();
        Path file = tempDir.resolve("nope.csv");
        assertThrows(IOException.class, () -> new CsvService().importFrom(w, file));
    }

    @Test
    void importSkipsInvalidLines() throws IOException {
        Path file = tempDir.resolve("bad.csv");
        Files.writeString(file, "type,category,amount\nINCOME,A,100\nBROKEN\nINCOME,B,notanumber\n");
        Wallet w = new Wallet();
        new CsvService().importFrom(w, file);
        assertEquals(1, w.getOperations().size());
        assertEquals(100, w.getBalance(), 1e-9);
    }

    @Test
    void exportHandlesCommasInCategory() throws IOException {
        Wallet w = new Wallet();
        w.addIncome("Зарплата, основная", 1000);
        Path file = tempDir.resolve("wallet.csv");
        new CsvService().export(w, file);

        Wallet restored = new Wallet();
        new CsvService().importFrom(restored, file);
        assertEquals(1000, restored.getBalance(), 1e-9);
        assertEquals(1000, restored.totalIncome(), 1e-9);
    }
}