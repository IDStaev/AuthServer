package bg.sofia.uni.fmi.authserver.handler;

import bg.sofia.uni.fmi.authserver.command.CommandParser;
import bg.sofia.uni.fmi.authserver.command.CommandType;
import bg.sofia.uni.fmi.authserver.command.ParsedCommand;
import bg.sofia.uni.fmi.authserver.exception.AuthException;
import bg.sofia.uni.fmi.authserver.logging.TechnicalLogger;
import bg.sofia.uni.fmi.authserver.service.AuthService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClientHandler implements Runnable {
    private static final String OK = "OK ";
    private static final String ERR = "ERR ";

    private final Socket socket;
    private final AuthService authService;
    private final CommandParser commandParser;
    private final TechnicalLogger techLogger;
    private final String clientIp;

    public ClientHandler(Socket socket, AuthService authService,
                         CommandParser commandParser, TechnicalLogger techLogger) {
        this.socket = socket;
        this.authService = authService;
        this.commandParser = commandParser;
        this.techLogger = techLogger;
        this.clientIp = socket.getInetAddress().getHostAddress();
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {

            String line;
            while ((line = in.readLine()) != null) {
                String response = handle(line);
                out.println(response);
            }
        } catch (IOException e) {
            techLogger.log("IO error on client " + clientIp, e);
        } finally {
            try { socket.close(); } catch (IOException ignored) { }
        }
    }

    private String handle(String rawLine) {
        try {
            ParsedCommand cmd = commandParser.parse(rawLine);
            String result = dispatch(cmd);
            return OK + result;
        } catch (AuthException e) {
            return ERR + e.getMessage();
        } catch (Exception e) {
            techLogger.log("Unexpected error processing request from " + clientIp + ": " + rawLine, e);
            return ERR + "Unable to process your request. See logs at: " + techLogger.getLogPath();
        }
    }

    private String dispatch(ParsedCommand cmd) throws AuthException {
        return switch (cmd.type()) {
            case REGISTER -> authService.register(
                    require(cmd, "--username"),
                    require(cmd, "--password"),
                    require(cmd, "--first-name"),
                    require(cmd, "--last-name"),
                    require(cmd, "--email")
            );
            case LOGIN -> {
                if (cmd.hasParam("--session-id")) {
                    yield authService.loginWithSession(require(cmd, "--session-id"));
                } else {
                    yield authService.loginWithCredentials(
                            require(cmd, "--username"),
                            require(cmd, "--password"),
                            clientIp
                    );
                }
            }
            case LOGOUT -> authService.logout(require(cmd, "--session-id"));
            case UPDATE_USER -> authService.updateUser(
                    require(cmd, "--session-id"),
                    cmd.param("--new-username"),
                    cmd.param("--new-first-name"),
                    cmd.param("--new-last-name"),
                    cmd.param("--new-email")
            );
            case RESET_PASSWORD -> authService.resetPassword(
                    require(cmd, "--session-id"),
                    require(cmd, "--username"),
                    require(cmd, "--old-password"),
                    require(cmd, "--new-password")
            );
            case ADD_ADMIN_USER -> authService.addAdminUser(
                    require(cmd, "--session-id"),
                    require(cmd, "--username"),
                    clientIp
            );
            case REMOVE_ADMIN_USER -> authService.removeAdminUser(
                    require(cmd, "--session-id"),
                    require(cmd, "--username"),
                    clientIp
            );
            case DELETE_USER -> authService.deleteUser(
                    require(cmd, "--session-id"),
                    require(cmd, "--username")
            );
            case UNKNOWN -> throw new bg.sofia.uni.fmi.authserver.exception.CommandParseException(
                    "Unknown command. Available commands: register, login, logout, update-user, " +
                    "reset-password, add-admin-user, remove-admin-user, delete-user");
        };
    }

    private String require(ParsedCommand cmd, String param) throws AuthException {
        String value = cmd.param(param);
        if (value == null || value.isBlank()) {
            throw new bg.sofia.uni.fmi.authserver.exception.CommandParseException(
                    "Missing required parameter: " + param);
        }
        return value;
    }
}
