package finance.service;

import finance.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    @Test
    void registerCreatesUser() {
        AuthService auth = new AuthService();
        User u = auth.register("alice", "pass");
        assertNotNull(u);
        assertEquals("alice", u.getLogin());
    }

    @Test
    void registerDuplicateReturnsNull() {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        assertNull(auth.register("alice", "other"));
    }

    @Test
    void registerBlankLoginReturnsNull() {
        AuthService auth = new AuthService();
        assertNull(auth.register("", "pass"));
        assertNull(auth.register(null, "pass"));
        assertNull(auth.register("   ", "pass"));
    }

    @Test
    void registerBlankPasswordReturnsNull() {
        AuthService auth = new AuthService();
        assertNull(auth.register("alice", ""));
        assertNull(auth.register("alice", null));
    }

    @Test
    void loginWithCorrectPassword() {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        User u = auth.login("alice", "pass");
        assertNotNull(u);
        assertEquals("alice", u.getLogin());
    }

    @Test
    void loginWithWrongPasswordReturnsNull() {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        assertNull(auth.login("alice", "wrong"));
    }

    @Test
    void loginWithUnknownUserReturnsNull() {
        AuthService auth = new AuthService();
        assertNull(auth.login("bob", "pass"));
    }

    @Test
    void findByLoginReturnsUser() {
        AuthService auth = new AuthService();
        auth.register("alice", "pass");
        assertNotNull(auth.findByLogin("alice"));
        assertNull(auth.findByLogin("bob"));
    }

    @Test
    void allReturnsAllUsers() {
        AuthService auth = new AuthService();
        auth.register("a", "1");
        auth.register("b", "2");
        auth.register("c", "3");
        assertEquals(3, auth.all().size());
    }
}