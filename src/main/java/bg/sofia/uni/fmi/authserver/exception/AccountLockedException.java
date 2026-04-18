package bg.sofia.uni.fmi.authserver.exception;

public class AccountLockedException extends AuthException {
    public AccountLockedException() {
        super("Account is temporarily locked due to too many failed login attempts. Try again later.");
    }
}
