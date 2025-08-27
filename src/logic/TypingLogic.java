package logic;

import java.util.HashMap;
import java.util.Map;

public class TypingLogic {
    
    // Accuracy calculation
    public static double calculateAccuracy(String reference, String typed) {
        int correct = 0;
        int len = Math.min(reference.length(), typed.length());

        for (int i = 0; i < len; i++) {
            if (reference.charAt(i) == typed.charAt(i)) correct++;
        }
        return ((double) correct / reference.length()) * 100;
    }

    // WPM calculation
    public static double calculateWPM(int charsTyped, long timeMillis) {
        double minutes = timeMillis / 60000.0;
        if (minutes <= 0) return 0;
        return (charsTyped / 5.0) / minutes; 
    }

    // Error statistics (expected → typed)
    public static Map<String, Integer> getErrorStats(String reference, String typed) {
        Map<String, Integer> errors = new HashMap<>();
        int len = Math.min(reference.length(), typed.length());

        for (int i = 0; i < len; i++) {
            if (reference.charAt(i) != typed.charAt(i)) {
                String key = reference.charAt(i) + "→" + typed.charAt(i);
                errors.put(key, errors.getOrDefault(key, 0) + 1);
            }
        }

        // Extra characters typed
        for (int i = reference.length(); i < typed.length(); i++) {
            String key = "extra→" + typed.charAt(i);
            errors.put(key, errors.getOrDefault(key, 0) + 1);
        }

        // Missing characters
        for (int i = typed.length(); i < reference.length(); i++) {
            String key = reference.charAt(i) + "→missing";
            errors.put(key, errors.getOrDefault(key, 0) + 1);
        }

        return errors;
    }
}
