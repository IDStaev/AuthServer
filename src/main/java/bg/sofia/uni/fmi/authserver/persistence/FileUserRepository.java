package bg.sofia.uni.fmi.authserver.persistence;

import bg.sofia.uni.fmi.authserver.exception.LastAdminException;
import bg.sofia.uni.fmi.authserver.model.User;
import bg.sofia.uni.fmi.authserver.model.UserRole;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class FileUserRepository implements UserRepository {
    private final Path storePath;
    private final UserSerializer serializer = new UserSerializer();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserRepository(Path storePath) throws IOException {
        this.storePath = storePath;
        Files.createDirectories(storePath.getParent());
        if (Files.exists(storePath)) {
            for (String line : Files.readAllLines(storePath)) {
                if (!line.isBlank()) {
                    User u = serializer.deserialize(line);
                    users.put(u.getUsername(), u);
                }
            }
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        lock.readLock().lock();
        try {
            return Optional.ofNullable(users.get(username));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void save(User user) {
        lock.writeLock().lock();
        try {
            users.put(user.getUsername(), user);
            flush();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void delete(String username) {
        lock.writeLock().lock();
        try {
            users.remove(username);
            flush();
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public List<User> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(users.values());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public long countByRole(UserRole role) {
        lock.readLock().lock();
        try {
            return users.values().stream().filter(u -> u.getRole() == role).count();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void removeAdminSafely(String username) throws LastAdminException {
        lock.writeLock().lock();
        try {
            long adminCount = users.values().stream().filter(u -> u.getRole() == UserRole.ADMIN).count();
            if (adminCount <= 1) {
                throw new LastAdminException();
            }
            User user = users.get(username);
            if (user != null) {
                user.setRole(UserRole.USER);
                flush();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void flush() {
        try {
            Path tmp = storePath.resolveSibling(storePath.getFileName() + ".tmp");
            List<String> lines = new ArrayList<>();
            for (User u : users.values()) {
                lines.add(serializer.serialize(u));
            }
            Files.write(tmp, lines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(tmp, storePath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to persist user store", e);
        }
    }
}
