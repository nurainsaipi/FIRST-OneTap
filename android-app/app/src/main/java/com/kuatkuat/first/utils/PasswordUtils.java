package com.kuatkuat.first.utils;

public class PasswordUtils {

    public static class StrengthResult {
        public final int level; // 1: Weak, 2: Moderate, 3: Strong, 4: Very Strong
        public final String label;
        public final int progressPercent;

        public StrengthResult(int level, String label, int progressPercent) {
            this.level = level;
            this.label = label;
            this.progressPercent = progressPercent;
        }
    }

    public static StrengthResult calculateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return new StrengthResult(1, "Weak", 15);
        }

        int score = 0;
        if (password.length() >= 6) score++;
        if (password.length() >= 10) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score++;

        if (score <= 1) {
            return new StrengthResult(1, "Weak", 25);
        } else if (score == 2 || score == 3) {
            return new StrengthResult(2, "Moderate", 60);
        } else if (score == 4) {
            return new StrengthResult(3, "Strong", 85);
        } else {
            return new StrengthResult(4, "Very Strong", 100);
        }
    }

    public static boolean isValidEmail(CharSequence target) {
        return target != null && android.util.Patterns.EMAIL_ADDRESS.matcher(target).matches();
    }
}
