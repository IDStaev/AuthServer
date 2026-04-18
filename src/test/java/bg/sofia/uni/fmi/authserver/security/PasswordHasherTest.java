package bg.sofia.uni.fmi.authserver.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    void hashAndVerifyMatchingPassword() {
        String salt = hasher.generateSalt();
        String hash = hasher.hash("secret", salt);
        assertTrue(hasher.verify("secret", salt, hash));
    }

    @Test
    void verifyRejectsWrongPassword() {
        String salt = hasher.generateSalt();
        String hash = hasher.hash("secret", salt);
        assertFalse(hasher.verify("wrong", salt, hash));
    }

    @Test
    void differentSaltProducesDifferentHash() {
        String salt1 = hasher.generateSalt();
        String salt2 = hasher.generateSalt();
        assertNotEquals(hasher.hash("password", salt1), hasher.hash("password", salt2));
    }

    @Test
    void saltIsNotBlank() {
        assertFalse(hasher.generateSalt().isBlank());
    }
}
