package bg.sofia.uni.fmi.authserver.model;

public class User {
    private String username;
    private String passwordHash;
    private String salt;
    private String firstName;
    private String lastName;
    private String email;
    private UserRole role;
    private int failedLoginAttempts;
    private long lockoutExpiryEpochMs;

    public User(String username, String passwordHash, String salt,
                String firstName, String lastName, String email, UserRole role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.role = role;
        this.failedLoginAttempts = 0;
        this.lockoutExpiryEpochMs = 0;
    }

    public boolean isLocked() {
        return lockoutExpiryEpochMs > System.currentTimeMillis();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public int getFailedLoginAttempts() { return failedLoginAttempts; }
    public void setFailedLoginAttempts(int failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }

    public long getLockoutExpiryEpochMs() { return lockoutExpiryEpochMs; }
    public void setLockoutExpiryEpochMs(long lockoutExpiryEpochMs) { this.lockoutExpiryEpochMs = lockoutExpiryEpochMs; }
}
