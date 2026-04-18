package bg.sofia.uni.fmi.authserver.audit;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.locks.ReentrantLock;

public class FileAuditLogger implements AuditLogger {
    private final Path auditDir;
    private final ReentrantLock lock = new ReentrantLock();

    public FileAuditLogger(Path auditDir) throws IOException {
        this.auditDir = auditDir;
        Files.createDirectories(auditDir);
    }

    @Override
    public void logFailedLogin(String username, String ip) {
        append(Instant.now() + "|FAILED_LOGIN|username=" + username + "|ip=" + ip);
    }

    @Override
    public void logConfigChangeStart(String operationId, String actorUsername, String actorIp,
                                     String targetUsername, String action) {
        append(Instant.now() + "|CONFIG_CHANGE_START|opId=" + operationId
                + "|actor=" + actorUsername + "|ip=" + actorIp
                + "|target=" + targetUsername + "|action=" + action);
    }

    @Override
    public void logConfigChangeEnd(String operationId, String actorUsername, String actorIp, boolean success) {
        append(Instant.now() + "|CONFIG_CHANGE_END|opId=" + operationId
                + "|actor=" + actorUsername + "|ip=" + actorIp
                + "|result=" + (success ? "SUCCESS" : "FAILURE"));
    }

    private void append(String line) {
        Path file = auditDir.resolve("audit-" + LocalDate.now() + ".log");
        lock.lock();
        try {
            Files.writeString(file, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("WARNING: Could not write audit log: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
