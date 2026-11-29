package com.example.secpass;

import java.util.List;

public record StrengthResult(int score, int maxScore, String label, List<String> tips) {
}
