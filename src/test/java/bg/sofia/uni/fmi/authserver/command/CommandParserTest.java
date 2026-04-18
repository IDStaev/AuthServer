package bg.sofia.uni.fmi.authserver.command;

import bg.sofia.uni.fmi.authserver.exception.CommandParseException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {
    private final CommandParser parser = new CommandParser();

    @Test
    void parsesRegisterCommand() throws CommandParseException {
        ParsedCommand cmd = parser.parse("register --username alice --password secret --first-name Alice --last-name Smith --email a@b.com");
        assertEquals(CommandType.REGISTER, cmd.type());
        assertEquals("alice", cmd.param("--username"));
        assertEquals("secret", cmd.param("--password"));
        assertEquals("Alice", cmd.param("--first-name"));
    }

    @Test
    void parsesLoginWithSessionId() throws CommandParseException {
        ParsedCommand cmd = parser.parse("login --session-id abc-123");
        assertEquals(CommandType.LOGIN, cmd.type());
        assertEquals("abc-123", cmd.param("--session-id"));
        assertFalse(cmd.hasParam("--username"));
    }

    @Test
    void unknownCommandMapsToUnknown() throws CommandParseException {
        ParsedCommand cmd = parser.parse("bogus-command --foo bar");
        assertEquals(CommandType.UNKNOWN, cmd.type());
    }

    @Test
    void throwsOnEmptyInput() {
        assertThrows(CommandParseException.class, () -> parser.parse(""));
    }

    @Test
    void throwsOnNullInput() {
        assertThrows(CommandParseException.class, () -> parser.parse(null));
    }

    @Test
    void parsesLogout() throws CommandParseException {
        ParsedCommand cmd = parser.parse("logout --session-id xyz");
        assertEquals(CommandType.LOGOUT, cmd.type());
        assertEquals("xyz", cmd.param("--session-id"));
    }
}
