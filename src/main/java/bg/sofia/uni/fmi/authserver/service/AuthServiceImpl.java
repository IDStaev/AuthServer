package bg.sofia.uni.fmi.authserver.service;

import bg.sofia.uni.fmi.authserver.audit.AuditLogger;
import bg.sofia.uni.fmi.authserver.config.ServerConfig;
import bg.sofia.uni.fmi.authserver.exception.*;
import bg.sofia.uni.fmi.authserver.model.Session;
import bg.sofia.uni.fmi.authserver.model.User;
import bg.sofia.uni.fmi.authserver.model.UserRole;
import bg.sofia.uni.fmi.authserver.persistence.UserRepository;
import bg.sofia.uni.fmi.authserver.security.PasswordHasher;
import bg.sofia.uni.fmi.authserver.security.SessionIdGenerator;

import java.util.UUID;

public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepo;
    private final SessionService sessionService;
    private final AuditLogger auditLogger;
    private final PasswordHasher hasher;
    private final ServerConfig config;

    public AuthServiceImpl(UserRepository userRepo, SessionService sessionService,
                           AuditLogger auditLogger, PasswordHasher hasher, ServerConfig config) {
        this.userRepo = userRepo;
        this.sessionService = sessionService;
        this.auditLogger = auditLogger;
        this.hasher = hasher;
        this.config = config;
    }

    @Override
    public String register(String username, String password, String firstName, String lastName, String email)
            throws AuthException {
        if (userRepo.findByUsername(username).isPresent()) {
            throw new UserAlreadyExistsException(username);
        }
        String salt = hasher.generateSalt();
        String hash = hasher.hash(password, salt);
        User user = new User(username, hash, salt, firstName, lastName, email, UserRole.USER);
        userRepo.save(user);
        Session session = sessionService.createSession(username, config.getSessionTtlMs());
        return "Registered successfully. Session ID: " + session.getSessionId();
    }

    @Override
    public String loginWithCredentials(String username, String password, String clientIp)
            throws AuthException {
        User user = userRepo.findByUsername(username)
                .orElseThrow(InvalidCredentialsException::new);

        if (user.isLocked()) {
            throw new AccountLockedException();
        }

        if (!hasher.verify(password, user.getSalt(), user.getPasswordHash())) {
            auditLogger.logFailedLogin(username, clientIp);
            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);
            if (attempts >= config.getLockoutMaxAttempts()) {
                user.setLockoutExpiryEpochMs(System.currentTimeMillis() + config.getLockoutDurationMs());
                user.setFailedLoginAttempts(0);
            }
            userRepo.save(user);
            throw new InvalidCredentialsException();
        }

        user.setFailedLoginAttempts(0);
        userRepo.save(user);
        sessionService.invalidateSessionForUser(username);
        Session session = sessionService.createSession(username, config.getSessionTtlMs());
        return "Logged in. Session ID: " + session.getSessionId();
    }

    @Override
    public String loginWithSession(String sessionId) throws AuthException {
        sessionService.findSession(sessionId)
                .orElseThrow(SessionExpiredException::new);
        return "Session is valid.";
    }

    @Override
    public String logout(String sessionId) throws AuthException {
        requireValidSession(sessionId);
        sessionService.invalidateSession(sessionId);
        return "Logged out successfully.";
    }

    @Override
    public String updateUser(String sessionId, String newUsername, String newFirstName,
                             String newLastName, String newEmail) throws AuthException {
        Session session = requireValidSession(sessionId);
        User user = requireUser(session.getUsername());

        if (newUsername != null && !newUsername.isBlank()) {
            if (!newUsername.equals(user.getUsername()) && userRepo.findByUsername(newUsername).isPresent()) {
                throw new UserAlreadyExistsException(newUsername);
            }
            String oldUsername = user.getUsername();
            user.setUsername(newUsername);
            userRepo.delete(oldUsername);
            sessionService.invalidateSessionForUser(oldUsername);
        }
        if (newFirstName != null && !newFirstName.isBlank()) user.setFirstName(newFirstName);
        if (newLastName != null && !newLastName.isBlank()) user.setLastName(newLastName);
        if (newEmail != null && !newEmail.isBlank()) user.setEmail(newEmail);

        userRepo.save(user);
        return "User updated successfully.";
    }

    @Override
    public String resetPassword(String sessionId, String username, String oldPassword, String newPassword)
            throws AuthException {
        requireValidSession(sessionId);
        User user = requireUser(username);

        if (!hasher.verify(oldPassword, user.getSalt(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        String newSalt = hasher.generateSalt();
        user.setSalt(newSalt);
        user.setPasswordHash(hasher.hash(newPassword, newSalt));
        userRepo.save(user);
        return "Password updated successfully.";
    }

    @Override
    public String addAdminUser(String sessionId, String targetUsername, String actorIp)
            throws AuthException {
        Session session = requireValidSession(sessionId);
        requireAdmin(session.getUsername());

        String opId = UUID.randomUUID().toString();
        auditLogger.logConfigChangeStart(opId, session.getUsername(), actorIp, targetUsername, "ADD_ADMIN");
        try {
            User target = requireUser(targetUsername);
            target.setRole(UserRole.ADMIN);
            userRepo.save(target);
            auditLogger.logConfigChangeEnd(opId, session.getUsername(), actorIp, true);
            return targetUsername + " is now an admin.";
        } catch (AuthException e) {
            auditLogger.logConfigChangeEnd(opId, session.getUsername(), actorIp, false);
            throw e;
        }
    }

    @Override
    public String removeAdminUser(String sessionId, String targetUsername, String actorIp)
            throws AuthException {
        Session session = requireValidSession(sessionId);
        requireAdmin(session.getUsername());
        requireUser(targetUsername);

        String opId = UUID.randomUUID().toString();
        auditLogger.logConfigChangeStart(opId, session.getUsername(), actorIp, targetUsername, "REMOVE_ADMIN");
        try {
            userRepo.removeAdminSafely(targetUsername);
            auditLogger.logConfigChangeEnd(opId, session.getUsername(), actorIp, true);
            return "Admin rights removed from " + targetUsername + ".";
        } catch (LastAdminException e) {
            auditLogger.logConfigChangeEnd(opId, session.getUsername(), actorIp, false);
            throw e;
        }
    }

    @Override
    public String deleteUser(String sessionId, String targetUsername) throws AuthException {
        Session session = requireValidSession(sessionId);
        requireAdmin(session.getUsername());
        requireUser(targetUsername);

        sessionService.invalidateSessionForUser(targetUsername);
        userRepo.delete(targetUsername);
        return "User " + targetUsername + " deleted.";
    }

    private Session requireValidSession(String sessionId) throws AuthException {
        return sessionService.findSession(sessionId)
                .orElseThrow(SessionNotFoundException::new);
    }

    private User requireUser(String username) throws UserNotFoundException {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    private void requireAdmin(String username) throws AuthException {
        User user = requireUser(username);
        if (user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedException("This operation requires administrator privileges.");
        }
    }
}
