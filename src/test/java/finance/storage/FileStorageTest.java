package finance.storage;

import finance.model.User;
import finance.model.Wallet;
import finance.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {

    @TempDir Path tempDir;

    @Test
    void savesAndLoadsEmptyWallet() throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        User user = new User("alice", "pass");
        fs.save(user);

        User user2 = new User("alice", "pass");
        fs.load(user2);
        assertEquals(0, user2.getWallet().getBalance(), 1e-9);
        assertTrue(user2.getWallet().getOperations().isEmpty());
    }

    @Test
    void savesAndLoadsWalletWithData() throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        User user = new User("alice", "pass");
        Wallet w = user.getWallet();
        w.addIncome("Зарплата", 1000);
        w.addExpense("Еда", 300);
        w.setBudget("Еда", 500);
        fs.save(user);

        User user2 = new User("alice", "pass");
        fs.load(user2);
        assertEquals(700,  user2.getWallet().getBalance(), 1e-9);
        assertEquals(1000, user2.getWallet().totalIncome(), 1e-9);
        assertEquals(300,  user2.getWallet().totalExpense(), 1e-9);
        assertEquals(500,  user2.getWallet().getBudgets().get("Еда"), 1e-9);
    }

    @Test
    void loadNonexistentFileDoesNotThrow() throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        User user = new User("ghost", "pass");
        fs.load(user);
        assertEquals(0, user.getWallet().getBalance(), 1e-9);
    }

    @Test
    void savesAndLoadsUsers() throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        AuthService auth1 = new AuthService();
        auth1.register("alice", "pass1");
        auth1.register("bob", "pass2");
        fs.saveUsers(auth1.all());

        AuthService auth2 = new AuthService();
        fs.loadUsers(auth2);
        assertNotNull(auth2.login("alice", "pass1"));
        assertNotNull(auth2.login("bob", "pass2"));
        assertNull(auth2.login("charlie", "x"));
    }

    @Test
    void loadUsersFromEmptyDirDoesNothing() throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        AuthService auth = new AuthService();
        fs.loadUsers(auth);
        assertEquals(0, auth.all().size());
    }
}