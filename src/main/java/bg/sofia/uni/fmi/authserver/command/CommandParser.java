package bg.sofia.uni.fmi.authserver.command;

import bg.sofia.uni.fmi.authserver.exception.CommandParseException;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class CommandParser {
    private static final Map<String, CommandType> COMMAND_MAP;

    static {
        Map<String, CommandType> m = new HashMap<>();
        m.put("register", CommandType.REGISTER);
        m.put("login", CommandType.LOGIN);
        m.put("logout", CommandType.LOGOUT);
        m.put("update-user", CommandType.UPDATE_USER);
        m.put("reset-password", CommandType.RESET_PASSWORD);
        m.put("add-admin-user", CommandType.ADD_ADMIN_USER);
        m.put("remove-admin-user", CommandType.REMOVE_ADMIN_USER);
        m.put("delete-user", CommandType.DELETE_USER);
        COMMAND_MAP = Collections.unmodifiableMap(m);
    }

    public ParsedCommand parse(String rawLine) throws CommandParseException {
        if (rawLine == null || rawLine.isBlank()) {
            throw new CommandParseException("Empty command.");
        }
        String[] tokens = rawLine.trim().split("\\s+");
        CommandType type = COMMAND_MAP.getOrDefault(tokens[0].toLowerCase(), CommandType.UNKNOWN);

        Map<String, String> params = new HashMap<>();
        int i = 1;
        while (i < tokens.length) {
            String token = tokens[i];
            if (token.startsWith("--")) {
                String key = token;
                if (i + 1 < tokens.length && !tokens[i + 1].startsWith("--")) {
                    params.put(key, tokens[i + 1]);
                    i += 2;
                } else {
                    params.put(key, "");
                    i++;
                }
            } else {
                i++;
            }
        }
        return new ParsedCommand(type, Collections.unmodifiableMap(params));
    }
}
