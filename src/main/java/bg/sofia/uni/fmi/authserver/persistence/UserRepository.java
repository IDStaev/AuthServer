package bg.sofia.uni.fmi.authserver.persistence;

import bg.sofia.uni.fmi.authserver.model.User;
import bg.sofia.uni.fmi.authserver.model.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByUsername(String username);
    void save(User user);
    void delete(String username);
    List<User> findAll();
    long countByRole(UserRole role);
    /**
     * Atomically checks that more than one admin exists, then demotes the user.
     * Throws LastAdminException if the user is the sole admin.
     */
    void removeAdminSafely(String username) throws bg.sofia.uni.fmi.authserver.exception.LastAdminException;
}
