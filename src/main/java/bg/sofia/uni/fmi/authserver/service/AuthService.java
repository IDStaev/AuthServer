package bg.sofia.uni.fmi.authserver.service;

import bg.sofia.uni.fmi.authserver.exception.AuthException;

public interface AuthService {
    String register(String username, String password, String firstName, String lastName, String email)
            throws AuthException;

    String loginWithCredentials(String username, String password, String clientIp)
            throws AuthException;

    String loginWithSession(String sessionId)
            throws AuthException;

    String logout(String sessionId)
            throws AuthException;

    String updateUser(String sessionId, String newUsername, String newFirstName,
                      String newLastName, String newEmail)
            throws AuthException;

    String resetPassword(String sessionId, String username, String oldPassword, String newPassword)
            throws AuthException;

    String addAdminUser(String sessionId, String targetUsername, String actorIp)
            throws AuthException;

    String removeAdminUser(String sessionId, String targetUsername, String actorIp)
            throws AuthException;

    String deleteUser(String sessionId, String targetUsername)
            throws AuthException;
}
