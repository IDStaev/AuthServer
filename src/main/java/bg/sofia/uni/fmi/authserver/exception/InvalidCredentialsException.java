package bg.sofia.uni.fmi.authserver.exception;

public class InvalidCredentialsException extends AuthException {
    public InvalidCredentialsException() {
        super("Invalid username or password.");
    }
}
