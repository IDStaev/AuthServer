package bg.sofia.uni.fmi.authserver.persistence;

import bg.sofia.uni.fmi.authserver.model.User;
import bg.sofia.uni.fmi.authserver.model.UserRole;

public class UserSerializer {
    private static final String DELIMITER = "|";
    private static final String DELIMITER_REGEX = "\\|";

    public String serialize(User user) {
        return String.join(DELIMITER,
                user.getUsername(),
                user.getPasswordHash(),
                user.getSalt(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name(),
                String.valueOf(user.getFailedLoginAttempts()),
                String.valueOf(user.getLockoutExpiryEpochMs())
        );
    }

    public User deserialize(String line) {
        String[] parts = line.split(DELIMITER_REGEX, -1);
        if (parts.length != 9) {
            throw new IllegalArgumentException("Malformed user record: " + line);
        }
        User user = new User(
                parts[0], parts[1], parts[2],
                parts[3], parts[4], parts[5],
                UserRole.valueOf(parts[6])
        );
        user.setFailedLoginAttempts(Integer.parseInt(parts[7]));
        user.setLockoutExpiryEpochMs(Long.parseLong(parts[8]));
        return user;
    }
}
