package ems.auth;

import java.util.Arrays;

/** Checks the fixed demonstration login credentials. */
public class AuthService {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    public boolean authenticate(String username, char[] password) {
        if (username == null || password == null) {
            return false;
        }
        boolean valid = USERNAME.equals(username.trim())
                && Arrays.equals(PASSWORD.toCharArray(), password);
        Arrays.fill(password, '\0');
        return valid;
    }
}
