package bg.sofia.uni.fmi.authserver.exception;

public class UserNotFoundException extends AuthException {
    public UserNotFoundException(String username) {
        super("User not found: " + username);
    }
}
