package bg.sofia.uni.fmi.authserver.persistence;

import bg.sofia.uni.fmi.authserver.exception.LastAdminException;
import bg.sofia.uni.fmi.authserver.model.User;
import bg.sofia.uni.fmi.authserver.model.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FileUserRepositoryTest {
    @TempDir
    Path tempDir;

    private FileUserRepository newRepo() throws IOException {
        return new FileUserRepository(tempDir.resolve("users.store"));
    }

    private User makeUser(String username, UserRole role) {
        return new User(username, "hash", "salt", "First", "Last", "e@e.com", role);
    }

    @Test
    void saveAndFindUser() throws IOException {
        FileUserRepository repo = newRepo();
        repo.save(makeUser("alice", UserRole.USER));
        Optional<User> found = repo.findByUsername("alice");
        assertTrue(found.isPresent());
        assertEquals("alice", found.get().getUsername());
    }

    @Test
    void findReturnsEmptyForMissingUser() throws IOException {
        FileUserRepository repo = newRepo();
        assertTrue(repo.findByUsername("nobody").isEmpty());
    }

    @Test
    void deleteRemovesUser() throws IOException {
        FileUserRepository repo = newRepo();
        repo.save(makeUser("bob", UserRole.USER));
        repo.delete("bob");
        assertTrue(repo.findByUsername("bob").isEmpty());
    }

    @Test
    void persistsAcrossReload() throws IOException {
        Path storePath = tempDir.resolve("users.store");
        FileUserRepository repo1 = new FileUserRepository(storePath);
        repo1.save(makeUser("carol", UserRole.ADMIN));

        FileUserRepository repo2 = new FileUserRepository(storePath);
        assertTrue(repo2.findByUsername("carol").isPresent());
        assertEquals(UserRole.ADMIN, repo2.findByUsername("carol").get().getRole());
    }

    @Test
    void countByRole() throws IOException {
        FileUserRepository repo = newRepo();
        repo.save(makeUser("admin1", UserRole.ADMIN));
        repo.save(makeUser("admin2", UserRole.ADMIN));
        repo.save(makeUser("user1", UserRole.USER));
        assertEquals(2, repo.countByRole(UserRole.ADMIN));
        assertEquals(1, repo.countByRole(UserRole.USER));
    }

    @Test
    void removeAdminSafelyThrowsWhenLastAdmin() throws IOException {
        FileUserRepository repo = newRepo();
        repo.save(makeUser("solo-admin", UserRole.ADMIN));
        assertThrows(LastAdminException.class, () -> repo.removeAdminSafely("solo-admin"));
    }

    @Test
    void removeAdminSafelySucceedsWhenMultipleAdmins() throws IOException, LastAdminException {
        FileUserRepository repo = newRepo();
        repo.save(makeUser("admin1", UserRole.ADMIN));
        repo.save(makeUser("admin2", UserRole.ADMIN));
        repo.removeAdminSafely("admin1");
        assertEquals(UserRole.USER, repo.findByUsername("admin1").get().getRole());
    }
}
