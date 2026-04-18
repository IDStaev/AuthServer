package bg.sofia.uni.fmi.authserver.logging;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;

public class TechnicalLogger {
    private final Path logPath;
    private final ReentrantLock lock = new ReentrantLock();

    public TechnicalLogger(Path logPath) throws IOException {
        this.logPath = logPath;
        Files.createDirectories(logPath.getParent());
    }

    public void log(String context, Throwable throwable) {
        String entry = buildEntry(context, throwable);
        System.err.print(entry);
        lock.lock();
        try {
            Files.writeString(logPath, entry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("WARNING: Could not write to technical log: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    public void log(String message) {
        String entry = Instant.now() + " [INFO] " + message + System.lineSeparator();
        System.err.print(entry);
        lock.lock();
        try {
            Files.writeString(logPath, entry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("WARNING: Could not write to technical log: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }

    public Path getLogPath() {
        return logPath;
    }

    private String buildEntry(String context, Throwable throwable) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        pw.println(Instant.now() + " [ERROR] " + context);
        if (throwable != null) {
            throwable.printStackTrace(pw);
        }
        pw.println("---");
        return sw.toString();
    }
}
