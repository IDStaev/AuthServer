package bg.sofia.uni.fmi.authserver;

import bg.sofia.uni.fmi.authserver.audit.FileAuditLogger;
import bg.sofia.uni.fmi.authserver.command.CommandParser;
import bg.sofia.uni.fmi.authserver.config.ServerConfig;
import bg.sofia.uni.fmi.authserver.handler.ClientHandler;
import bg.sofia.uni.fmi.authserver.logging.TechnicalLogger;
import bg.sofia.uni.fmi.authserver.persistence.FileUserRepository;
import bg.sofia.uni.fmi.authserver.security.PasswordHasher;
import bg.sofia.uni.fmi.authserver.service.AuthService;
import bg.sofia.uni.fmi.authserver.service.AuthServiceImpl;
import bg.sofia.uni.fmi.authserver.service.SessionServiceImpl;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    public static void main(String[] args) throws IOException {
        InputStream configStream = Server.class.getClassLoader().getResourceAsStream("server.properties");
        if (configStream == null) {
            System.err.println("server.properties not found on classpath");
            System.exit(1);
        }
        ServerConfig config = new ServerConfig(configStream);

        TechnicalLogger techLogger = new TechnicalLogger(Path.of(config.getTechnicalLogPath()));
        FileAuditLogger auditLogger = new FileAuditLogger(Path.of(config.getAuditLogDir()));
        FileUserRepository userRepo = new FileUserRepository(Path.of(config.getUserStorePath()));
        SessionServiceImpl sessionService = new SessionServiceImpl();
        PasswordHasher hasher = new PasswordHasher();
        CommandParser commandParser = new CommandParser();

        AuthService authService = new AuthServiceImpl(userRepo, sessionService, auditLogger, hasher, config);

        ExecutorService executor = Executors.newFixedThreadPool(50);

        System.out.println("AuthServer listening on port " + config.getPort());
        try (ServerSocket serverSocket = new ServerSocket(config.getPort())) {
            while (true) {
                Socket client = serverSocket.accept();
                executor.submit(new ClientHandler(client, authService, commandParser, techLogger));
            }
        } catch (IOException e) {
            techLogger.log("Server encountered a fatal error", e);
            throw e;
        }
    }
}
