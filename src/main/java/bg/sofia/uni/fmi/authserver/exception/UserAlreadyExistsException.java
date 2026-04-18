package bg.sofia.uni.fmi.authserver.exception;

public class UserAlreadyExistsException extends AuthException {
    public UserAlreadyExistsException(String username) {
        super("User already exists: " + username);
    }
}
