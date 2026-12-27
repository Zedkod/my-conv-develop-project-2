package finance;

import finance.cli.CLI;
import finance.service.AuthService;
import finance.storage.FileStorage;
import finance.storage.WalletStorage;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        WalletStorage storage = new FileStorage("data");
        AuthService auth = new AuthService();
        storage.loadUsers(auth);

        CLI cli = new CLI(auth, storage);
        try {
            cli.run();
        } finally {
            try {
                storage.saveUsers(auth.all());
            } catch (IOException e) {
                System.err.println("Ошибка сохранения списка пользователей: " + e.getMessage());
            }
        }
    }
}