package finance.cli;

import finance.model.Operation;
import finance.model.User;
import finance.model.Wallet;
import finance.service.AuthService;
import finance.service.CsvService;
import finance.storage.WalletStorage;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

/** Интерфейс командной строки. */
public class CLI {
    private final AuthService auth;
    private final WalletStorage storage;
    private final CsvService csv = new CsvService();
    private final Scanner sc;
    private final PrintStream out;
    private User currentUser;

    public CLI(AuthService auth, WalletStorage storage, Scanner sc, PrintStream out) {
        this.auth = auth;
        this.storage = storage;
        this.sc = sc;
        this.out = out;
    }

    public CLI(AuthService auth, WalletStorage storage) {
        this(auth, storage, new Scanner(System.in), System.out);
    }

    public void run() {
        out.println("=== Менеджер личных финансов ===");
        while (true) {
            if (currentUser == null) {
                if (!authLoop()) break;
            } else {
                if (!commandLoop()) break;
            }
        }
        out.println("До свидания!");
    }

    //  Авторизация 

    private boolean authLoop() {
        out.println();
        out.println("1) Войти");
        out.println("2) Зарегистрироваться");
        out.println("0) Выйти из приложения");
        out.print("Выбор: ");
        if (!sc.hasNextLine()) return false;
        String cmd = sc.nextLine().trim();
        switch (cmd) {
            case "0" -> { return false; }
            case "1" -> {
                out.print("Логин: ");
                if (!sc.hasNextLine()) return false;
                String login = sc.nextLine().trim();
                out.print("Пароль: ");
                if (!sc.hasNextLine()) return false;
                String pass = sc.nextLine().trim();
                User u = auth.login(login, pass);
                if (u == null) {
                    out.println("Неверный логин или пароль.");
                } else {
                    try { storage.load(u); }
                    catch (IOException e) { out.println("Ошибка загрузки кошелька: " + e.getMessage()); }
                    currentUser = u;
                    out.println("Добро пожаловать, " + u.getLogin() + "!");
                }
            }
            case "2" -> {
                out.print("Логин: ");
                if (!sc.hasNextLine()) return false;
                String login = sc.nextLine().trim();
                out.print("Пароль: ");
                if (!sc.hasNextLine()) return false;
                String pass = sc.nextLine().trim();
                User u = auth.register(login, pass);
                if (u == null) {
                    out.println("Не удалось зарегистрироваться (пустой логин/пароль или логин занят).");
                } else {
                    currentUser = u;
                    out.println("Пользователь " + u.getLogin() + " зарегистрирован.");
                }
            }
            default -> out.println("Неизвестная команда.");
        }
        return true;
    }

    //  Основной цикл команд 

    private boolean commandLoop() {
        out.print("> ");
        if (!sc.hasNextLine()) return false;
        String line = sc.nextLine().trim();
        if (line.isEmpty()) return true;

        int space = line.indexOf(' ');
        String cmd  = (space == -1 ? line : line.substring(0, space)).toLowerCase();
        String rest = (space == -1 ? "" : line.substring(space + 1).trim());

        try {
            switch (cmd) {
                case "help"     -> printHelp();
                case "logout"   -> { saveCurrent(); currentUser = null; out.println("Выход из аккаунта."); }
                case "exit"     -> { saveCurrent(); return false; }
                case "income"   -> doIncome(rest);
                case "expense"  -> doExpense(rest);
                case "budget"   -> doBudget(rest);
                case "balance"  -> out.printf("Текущий баланс: %.2f%n", currentUser.getWallet().getBalance());
                case "stats"    -> printStats();
                case "sum"      -> doSum(rest);
                case "transfer" -> doTransfer(rest);
                case "export"   -> doExport(rest);
                case "import"   -> doImport(rest);
                default -> out.println("Неизвестная команда. Введите 'help'.");
            }
        } catch (IllegalArgumentException e) {
            out.println("Ошибка: " + e.getMessage());
        } catch (Exception e) {
            out.println("Непредвиденная ошибка: " + e.getMessage());
        }
        return true;
    }

    //  Команды 

    private void doIncome(String rest) {
        String[] p = splitCategoryAmount(rest, "income <категория> <сумма>");
        double amount = parseAmount(p[1]);
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля.");
        currentUser.getWallet().addIncome(p[0], amount);
        out.printf("Доход %.2f добавлен в '%s'.%n", amount, p[0]);
    }

    private void doExpense(String rest) {
        String[] p = splitCategoryAmount(rest, "expense <категория> <сумма>");
        double amount = parseAmount(p[1]);
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля.");
        currentUser.getWallet().addExpense(p[0], amount);
        out.printf("Расход %.2f добавлен в '%s'.%n", amount, p[0]);
        checkAlerts(p[0]);
    }

    private void doBudget(String rest) {
        String[] p = splitCategoryAmount(rest, "budget <категория> <лимит>");
        double limit = parseAmount(p[1]);
        if (limit <= 0) throw new IllegalArgumentException("Лимит должен быть больше нуля.");
        currentUser.getWallet().setBudget(p[0], limit);
        out.printf("Бюджет '%s' установлен: %.2f%n", p[0], limit);
    }

    private void doTransfer(String rest) {
        if (rest.isEmpty()) throw new IllegalArgumentException("Использование: transfer <логин> <сумма>");
        int space = rest.indexOf(' ');
        if (space == -1) throw new IllegalArgumentException("Использование: transfer <логин> <сумма>");
        String targetLogin = rest.substring(0, space).trim();
        double amount = parseAmount(rest.substring(space + 1));
        if (amount <= 0) throw new IllegalArgumentException("Сумма должна быть больше нуля.");
        if (targetLogin.equals(currentUser.getLogin()))
            throw new IllegalArgumentException("Нельзя перевести самому себе.");
        User target = auth.findByLogin(targetLogin);
        if (target == null) throw new IllegalArgumentException("Пользователь '" + targetLogin + "' не найден.");
        if (currentUser.getWallet().getBalance() < amount)
            throw new IllegalArgumentException("Недостаточно средств на балансе.");

        currentUser.getWallet().addExpense("Перевод", amount);
        target.getWallet().addIncome("Перевод", amount);
        try { storage.save(target); }
        catch (IOException e) { out.println("Внимание: не удалось сохранить кошелёк получателя: " + e.getMessage()); }
        out.printf("Переведено %.2f пользователю %s.%n", amount, targetLogin);
    }

    private void doSum(String rest) {
        if (rest.isEmpty()) throw new IllegalArgumentException("Использование: sum <категория>[, <категория> ...]");
        String[] raw = rest.split(",");
        Wallet w = currentUser.getWallet();
        Map<String, Double> expenses = w.byCategory(Operation.Type.EXPENSE);
        double total = 0;
        List<String> notFound = new ArrayList<>();
        for (String r : raw) {
            String cat = r.trim();
            if (cat.isEmpty()) continue;
            Double v = expenses.get(cat);
            if (v == null) notFound.add(cat);
            else {
                out.printf("  %s: %.2f%n", cat, v);
                total += v;
            }
        }
        if (!notFound.isEmpty()) out.println("Категории не найдены (нет расходов): " + String.join(", ", notFound));
        out.printf("Итого по выбранным категориям: %.2f%n", total);
    }

    private void doExport(String rest) {
        if (rest.isEmpty()) throw new IllegalArgumentException("Использование: export <файл.csv>");
        try {
            csv.export(currentUser.getWallet(), Path.of(rest));
            out.println("Кошелёк экспортирован в " + rest);
        } catch (IOException e) {
            out.println("Ошибка экспорта: " + e.getMessage());
        }
    }

    private void doImport(String rest) {
        if (rest.isEmpty()) throw new IllegalArgumentException("Использование: import <файл.csv>");
        try {
            csv.importFrom(currentUser.getWallet(), Path.of(rest));
            out.println("Кошелёк импортирован из " + rest);
        } catch (IOException e) {
            out.println("Ошибка импорта: " + e.getMessage());
        }
    }

    //  Статистика 

    private void printStats() {
        Wallet w = currentUser.getWallet();
        out.println();
        out.printf("Общий доход: %.2f%n", w.totalIncome());
        Map<String, Double> inc = w.byCategory(Operation.Type.INCOME);
        if (!inc.isEmpty()) {
            out.println("Доходы по категориям:");
            inc.forEach((c, v) -> out.printf("  %s: %.2f%n", c, v));
        }
        out.printf("Общие расходы: %.2f%n", w.totalExpense());
        Map<String, Double> exp = w.byCategory(Operation.Type.EXPENSE);
        if (!exp.isEmpty()) {
            out.println("Расходы по категориям:");
            exp.forEach((c, v) -> out.printf("  %s: %.2f%n", c, v));
        }
        if (!w.getBudgets().isEmpty()) {
            out.println("Бюджет по категориям:");
            w.getBudgets().forEach((c, lim) -> {
                double spent = w.expenseByCategory(c);
                out.printf("  %s: %.2f, Оставшийся бюджет: %.2f%n", c, lim, lim - spent);
            });
        }
        out.printf("Баланс кошелька: %.2f%n", w.getBalance());
    }

    //  Оповещения 

    private void checkAlerts(String category) {
        Wallet w = currentUser.getWallet();
        if (w.totalExpense() > w.totalIncome()) {
            out.println("[ВНИМАНИЕ] Расходы превысили доходы!");
        }
        if (w.getBalance() < 0) {
            out.printf("[ВНИМАНИЕ] Баланс кошелька отрицательный: %.2f%n", w.getBalance());
        }
        Double limit = w.getBudgets().get(category);
        if (limit == null || limit <= 0) return;
        double spent = w.expenseByCategory(category);
        double rem = limit - spent;
        if (rem < 0) {
            out.printf("[ВНИМАНИЕ] Превышен бюджет '%s': перерасход %.2f%n", category, -rem);
        } else if (spent >= limit * 0.8) {
            out.printf("[ВНИМАНИЕ] Израсходовано %.0f%% бюджета '%s' (остаток %.2f)%n",
                    100.0 * spent / limit, category, rem);
        }
    }

    //  Вспомогательное 

    private String[] splitCategoryAmount(String rest, String usage) {
        if (rest.isEmpty()) throw new IllegalArgumentException("Использование: " + usage);
        int last = rest.lastIndexOf(' ');
        if (last == -1) throw new IllegalArgumentException("Использование: " + usage);
        String category = rest.substring(0, last).trim();
        if (category.isEmpty()) throw new IllegalArgumentException("Категория не может быть пустой.");
        return new String[] { category, rest.substring(last + 1) };
    }

    private double parseAmount(String s) {
        try { return Double.parseDouble(s.replace(",", ".")); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Некорректная сумма: '" + s + "'"); }
    }

    private void saveCurrent() {
        if (currentUser == null) return;
        try {
            storage.save(currentUser);
            out.println("Данные кошелька сохранены.");
        } catch (IOException e) {
            out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void printHelp() {
        out.println("""
            Доступные команды:
              income <категория> <сумма>      добавить доход
              expense <категория> <сумма>     добавить расход
              budget <категория> <лимит>      установить/изменить бюджет
              balance                         показать текущий баланс
              stats                           полная статистика
              sum <кат1>[, <кат2>, ...]       расходы по выбранным категориям
              transfer <логин> <сумма>        перевод другому пользователю
              export <файл.csv>               выгрузить кошелёк в CSV
              import <файл.csv>               загрузить кошелёк из CSV
              logout                          выйти из аккаунта
              exit                            выйти из приложения (с сохранением)
              help                            эта справка
            """);
    }
}