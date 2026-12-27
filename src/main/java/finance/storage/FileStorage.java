package finance.storage;

import finance.model.Operation;
import finance.model.User;
import finance.model.Wallet;
import finance.service.AuthService;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Файловое хранилище: data/users.txt + data/<login>_wallet.txt. */
public class FileStorage implements WalletStorage {
    private final Path dataDir;

    public FileStorage(String dir) throws IOException {
        this.dataDir = Paths.get(dir);
        Files.createDirectories(dataDir);
    }

    private Path walletFile(String login) { return dataDir.resolve(login + "_wallet.txt"); }
    private Path usersFile()              { return dataDir.resolve("users.txt"); }

    @Override
    public void save(User user) throws IOException {
        Wallet w = user.getWallet();
        List<String> lines = new ArrayList<>();
        for (Operation o : w.getOperations()) {
            lines.add(o.getType() + "|" + o.getCategory() + "|" + o.getAmount());
        }
        for (Map.Entry<String, Double> e : w.getBudgets().entrySet()) {
            lines.add("BUDGET|" + e.getKey() + "|" + e.getValue());
        }
        Files.write(walletFile(user.getLogin()), lines);
    }

    @Override
    public void load(User user) throws IOException {
        Path f = walletFile(user.getLogin());
        if (!Files.exists(f)) return;
        user.getWallet().clear();
        for (String line : Files.readAllLines(f)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|");
            if (p[0].equals("BUDGET")) {
                user.getWallet().setBudget(p[1], Double.parseDouble(p[2]));
            } else {
                Operation.Type t = Operation.Type.valueOf(p[0]);
                double amt = Double.parseDouble(p[2]);
                if (t == Operation.Type.INCOME) user.getWallet().addIncome(p[1], amt);
                else                            user.getWallet().addExpense(p[1], amt);
            }
        }
    }

    @Override
    public void saveUsers(Collection<User> users) throws IOException {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.getLogin() + "|" + u.getPassword());
        Files.write(usersFile(), lines);
    }

    @Override
    public void loadUsers(AuthService auth) throws IOException {
        Path f = usersFile();
        if (!Files.exists(f)) return;
        for (String line : Files.readAllLines(f)) {
            if (line.isBlank()) continue;
            String[] p = line.split("\\|");
            if (p.length == 2) auth.register(p[0], p[1]);
        }
    }
}