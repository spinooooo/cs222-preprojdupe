package client.modelmanager;

import java.security.SecureRandom;

public class PasswordManager {

    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateResidentPassword() {
        StringBuilder sb = new StringBuilder("res-");

        for (int i = 0; i < 5; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }

        return sb.toString();
    }
}
