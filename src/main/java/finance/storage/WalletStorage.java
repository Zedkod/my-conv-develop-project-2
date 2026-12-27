package finance.storage;

import finance.model.User;
import finance.service.AuthService;
import java.io.IOException;
import java.util.Collection;

/** Хранилище */
public interface WalletStorage {
    void save(User user) throws IOException;
    void load(User user) throws IOException;
    void saveUsers(Collection<User> users) throws IOException;
    void loadUsers(AuthService auth) throws IOException;
}