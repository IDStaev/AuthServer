package bg.sofia.uni.fmi.authserver.exception;

public class LastAdminException extends AuthException {
    public LastAdminException() {
        super("Cannot remove the last administrator from the system.");
    }
}
