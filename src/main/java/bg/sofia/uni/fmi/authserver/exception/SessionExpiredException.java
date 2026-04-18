package bg.sofia.uni.fmi.authserver.exception;

public class SessionExpiredException extends AuthException {
    public SessionExpiredException() {
        super("Session has expired. Please log in again.");
    }
}
