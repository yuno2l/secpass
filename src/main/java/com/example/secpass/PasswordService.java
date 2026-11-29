package com.example.secpass;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    static final int MIN_LENGTH = 8;
    static final int MAX_LENGTH = 128;
    static final int MAX_SCORE = 6;

    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{};:,.?";

    private static final String[] LABELS = {
        "Very weak", "Very weak", "Weak", "Fair", "Good", "Strong", "Very strong"
    };

    private static final Set<String> COMMON_WEAK = Set.of(
        "password", "123456", "12345678", "123456789", "qwerty", "azerty",
        "admin", "letmein", "welcome", "iloveyou", "abc123", "password1");

    private static final Pattern REPEATS = Pattern.compile("(.)\\1{2,}");

    private final SecureRandom random = new SecureRandom();

    public StrengthResult analyze(String candidate) {
        List<String> tips = new ArrayList<>();

        if (COMMON_WEAK.contains(candidate.toLowerCase(Locale.ROOT))) {
            tips.add("This is one of the most common passwords.");
            return new StrengthResult(0, MAX_SCORE, LABELS[0], tips);
        }

        int score = 0;
        int length = candidate.length();

        if (length >= MIN_LENGTH) {
            score++;
        } else {
            tips.add("Use at least 8 characters.");
        }
        if (length >= 12) {
            score++;
        } else {
            tips.add("12 characters or more is much safer.");
        }
        score += check(containsAny(candidate, LOWER), "Add lowercase letters.", tips);
        score += check(containsAny(candidate, UPPER), "Add uppercase letters.", tips);
        score += check(containsAny(candidate, DIGITS), "Add digits.", tips);
        score += check(containsAny(candidate, SYMBOLS), "Add symbols such as ! or #.", tips);

        if (REPEATS.matcher(candidate).find()) {
            score = Math.max(0, score - 1);
            tips.add("Avoid repeating the same character three times in a row.");
        }

        return new StrengthResult(score, MAX_SCORE, LABELS[score], tips);
    }

    public String generate(int length) {
        if (length < MIN_LENGTH || length > MAX_LENGTH) {
            throw new IllegalArgumentException(
                "length must be between " + MIN_LENGTH + " and " + MAX_LENGTH);
        }
        String all = LOWER + UPPER + DIGITS + SYMBOLS;
        List<Character> chars = new ArrayList<>(length);
        chars.add(pick(LOWER));
        chars.add(pick(UPPER));
        chars.add(pick(DIGITS));
        chars.add(pick(SYMBOLS));
        while (chars.size() < length) {
            chars.add(pick(all));
        }
        Collections.shuffle(chars, random);

        StringBuilder sb = new StringBuilder(length);
        for (char c : chars) {
            sb.append(c);
        }
        return sb.toString();
    }

    private char pick(String alphabet) {
        return alphabet.charAt(random.nextInt(alphabet.length()));
    }

    private static boolean containsAny(String value, String alphabet) {
        for (int i = 0; i < value.length(); i++) {
            if (alphabet.indexOf(value.charAt(i)) >= 0) {
                return true;
            }
        }
        return false;
    }

    private static int check(boolean ok, String tip, List<String> tips) {
        if (ok) {
            return 1;
        }
        tips.add(tip);
        return 0;
    }
}
