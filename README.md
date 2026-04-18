# AuthServer

A multi-threaded Java authentication and authorization server with a CLI client.

## Requirements

- Java 26
- Maven 3.x

## Running

**Start the server:**
```bash
mvn exec:java "-Dexec.mainClass=bg.sofia.uni.fmi.authserver.Server"
```

**Start the client** (in a second terminal):
```bash
mvn exec:java "-Dexec.mainClass=bg.sofia.uni.fmi.authserver.client.AuthClient"
```

The client connects to `localhost:7777` by default. To connect to a different host/port:
```bash
mvn exec:java "-Dexec.mainClass=bg.sofia.uni.fmi.authserver.client.AuthClient" "-Dexec.args=--host localhost --port 7777"
```

## Commands

| Command | Access |
|---|---|
| `register --username <u> --password <p> --first-name <fn> --last-name <ln> --email <e>` | Anyone |
| `login --username <u> --password <p>` | Anyone |
| `login --session-id <sid>` | Anyone |
| `logout --session-id <sid>` | Authenticated |
| `update-user --session-id <sid> [--new-username <u>] [--new-first-name <fn>] [--new-last-name <ln>] [--new-email <e>]` | Authenticated |
| `reset-password --session-id <sid> --username <u> --old-password <op> --new-password <np>` | Authenticated |
| `add-admin-user --session-id <sid> --username <u>` | Admin |
| `remove-admin-user --session-id <sid> --username <u>` | Admin |
| `delete-user --session-id <sid> --username <u>` | Admin |

After `register` or `login`, the server returns a session ID. Use it for all subsequent commands.

## Configuration

Edit `src/main/resources/server.properties`:

```properties
server.port=7777
session.ttl.seconds=300
lockout.max.attempts=5
lockout.duration.seconds=300
user.store.path=data/users.store
audit.log.dir=data/audit
technical.log.path=data/technical.log
```

Data files are created automatically on first run.

## Running Tests

```bash
mvn test
```
