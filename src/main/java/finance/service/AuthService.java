package finance.service;

import finance.model.User;
import java.util.*;

/** Регистрация и вход пользователей (данные в памяти). */
public class AuthService {
    private final Map<String, User> users = new HashMap<>();

    public User register(String login, String password) {
        if (login == null || login.isBlank())       return null;
        if (password == null || password.isBlank()) return null;
        if (users.containsKey(login))               return null;
        User u = new User(login, password);
        users.put(login, u);
        return u;
    }

    public User login(String login, String password) {
        User u = users.get(login);
        return (u != null && u.getPassword().equals(password)) ? u : null;
    }

    public User findByLogin(String login) { return users.get(login); }
    public Collection<User> all()         { return users.values(); }
}