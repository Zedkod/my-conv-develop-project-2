package finance.cli;

import finance.service.AuthService;
import finance.storage.FileStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class CLITest {

    @TempDir Path tempDir;

    private String runCLI(String input, AuthService auth) throws IOException {
        FileStorage fs = new FileStorage(tempDir.toString());
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8);
        new CLI(auth, fs, new Scanner(new StringReader(input)), ps).run();
        return baos.toString(StandardCharsets.UTF_8);
    }

    @Test
    void registerAndExit() throws IOException {
        String output = runCLI("2\nalice\npass\nexit\n", new AuthService());
        assertTrue(output.contains("зарегистрирован"));
        assertTrue(output.contains("сохранены") || output.contains("До свидания"));
    }

    @Test
    void loginExistingUserAndAddIncome() throws IOException {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        String output = runCLI("1\nalice\npass\nincome Зарплата 1000\nstats\nexit\n", auth);
        assertTrue(output.contains("Добро пожаловать"));
        assertTrue(output.contains("1000"));
    }

    @Test
    void invalidLogin() throws IOException {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        String output = runCLI("1\nalice\nwrong\n0\n", auth);
        assertTrue(output.contains("Неверный"));
    }

    @Test
    void budgetExceededAlert() throws IOException {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        String output = runCLI("1\nalice\npass\nincome Зарплата 1000\nbudget Еда 100\nexpense Еда 200\nexit\n", auth);
        assertTrue(output.contains("Превышен бюджет"));
    }

    @Test
    void exportCommand() throws IOException {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        Path csv = tempDir.resolve("out.csv");
        String output = runCLI("1\nalice\npass\nincome Зарплата 500\nexport " + csv + "\nexit\n", auth);
        assertTrue(output.contains("экспортирован"));
        assertTrue(Files.exists(csv));
    }

    @Test
    void transferBetweenUsers() throws IOException {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        auth.register("bob", "pass");
        String output = runCLI("1\nalice\npass\nincome Зарплата 1000\ntransfer bob 300\nexit\n", auth);
        assertTrue(output.contains("Переведено"));
        assertEquals(300, auth.findByLogin("bob").getWallet().getBalance(), 1e-9);
    }
}