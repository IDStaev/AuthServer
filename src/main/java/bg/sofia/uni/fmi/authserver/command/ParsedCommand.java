package bg.sofia.uni.fmi.authserver.command;

import java.util.Map;

public record ParsedCommand(CommandType type, Map<String, String> params) {
    public String param(String key) {
        return params.get(key);
    }

    public boolean hasParam(String key) {
        return params.containsKey(key);
    }
}
