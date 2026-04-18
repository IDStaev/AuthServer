package bg.sofia.uni.fmi.authserver.exception;

public class SessionNotFoundException extends AuthException {
    public SessionNotFoundException() {
        super("Session not found. Please log in.");
    }
}
