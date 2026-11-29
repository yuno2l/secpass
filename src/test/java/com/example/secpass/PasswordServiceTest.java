package com.example.secpass;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasswordServiceTest {

    private final PasswordService service = new PasswordService();

    @Test
    void commonPasswordScoresZero() {
        StrengthResult result = service.analyze("Password");
        assertEquals(0, result.score());
        assertEquals("Very weak", result.label());
        assertFalse(result.tips().isEmpty());
    }

    @Test
    void shortPasswordGetsTips() {
        StrengthResult result = service.analyze("ab1");
        assertTrue(result.score() < 3);
        assertTrue(result.tips().contains("Use at least 8 characters."));
    }

    @Test
    void strongPasswordScoresMax() {
        StrengthResult result = service.analyze("Tr0ub4dor&3-Horse!");
        assertEquals(PasswordService.MAX_SCORE, result.score());
        assertEquals("Very strong", result.label());
        assertTrue(result.tips().isEmpty());
    }

    @Test
    void repeatedCharactersArePenalised() {
        StrengthResult result = service.analyze("aaaBcd1!xyz9");
        assertTrue(result.tips().contains("Avoid repeating the same character three times in a row."));
        assertEquals(PasswordService.MAX_SCORE - 1, result.score());
    }

    @Test
    void generatedPasswordHasRequestedLengthAndAllClasses() {
        String generated = service.generate(20);
        assertEquals(20, generated.length());
        assertTrue(generated.matches(".*[a-z].*"));
        assertTrue(generated.matches(".*[A-Z].*"));
        assertTrue(generated.matches(".*[0-9].*"));
        assertTrue(generated.matches(".*[^a-zA-Z0-9].*"));
    }

    @Test
    void generatedPasswordsDiffer() {
        assertNotEquals(service.generate(24), service.generate(24));
    }

    @Test
    void invalidLengthIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.generate(3));
        assertThrows(IllegalArgumentException.class, () -> service.generate(500));
    }
}
