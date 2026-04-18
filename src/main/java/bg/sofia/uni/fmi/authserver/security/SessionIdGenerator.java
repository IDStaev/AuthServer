package bg.sofia.uni.fmi.authserver.security;

import java.util.UUID;

public class SessionIdGenerator {
    public String generate() {
        return UUID.randomUUID().toString();
    }
}
