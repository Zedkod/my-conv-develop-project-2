package finance.service;

import finance.model.Operation;
import finance.model.Wallet;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Экспорт и импорт кошелька в CSV. */
public class CsvService {

    public void export(Wallet wallet, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("type,category,amount");
        for (Operation o : wallet.getOperations()) {
            lines.add(o.getType() + "," + escape(o.getCategory()) + "," + o.getAmount());
        }
        for (Map.Entry<String, Double> e : wallet.getBudgets().entrySet()) {
            lines.add("BUDGET," + escape(e.getKey()) + "," + e.getValue());
        }
        Files.write(file, lines);
    }

    public void importFrom(Wallet wallet, Path file) throws IOException {
        if (!Files.exists(file)) throw new IOException("Файл не найден: " + file);
        List<String> lines = Files.readAllLines(file);
        if (lines.isEmpty()) return;
        int start = lines.get(0).startsWith("type,") ? 1 : 0;
        for (int i = start; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) continue;
            String[] parts = parseCsvLine(line);
            if (parts.length < 3) continue;
            String type = parts[0].trim().toUpperCase();
            String category = parts[1].trim();
            if (category.isEmpty()) continue;
            double amount;
            try { amount = Double.parseDouble(parts[2].trim()); }
            catch (NumberFormatException ex) { continue; }
            if (amount < 0) continue;
            switch (type) {
                case "INCOME"  -> wallet.addIncome(category, amount);
                case "EXPENSE" -> wallet.addExpense(category, amount);
                case "BUDGET"  -> wallet.setBudget(category, amount);
                default        -> { }
            }
        }
    }

    private String escape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String[] parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') { cur.append('"'); i++; }
                    else inQuotes = false;
                } else cur.append(c);
            } else {
                if (c == '"') inQuotes = true;
                else if (c == ',') { result.add(cur.toString()); cur.setLength(0); }
                else cur.append(c);
            }
        }
        result.add(cur.toString());
        return result.toArray(new String[0]);
    }
}