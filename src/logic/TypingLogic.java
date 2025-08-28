package logic;

import java.util.*;
import java.util.Map;

public class TypingLogic {
    

    // Word-based accuracy
    public static double calculateAccuracy(String reference, String typed) {
        String[] refWords = reference.trim().split("\\s+");
        String[] typedWords = typed.trim().split("\\s+");

        int correct = 0;
        int total = refWords.length;

        for (int i = 0; i < Math.min(refWords.length, typedWords.length); i++) {
            if (refWords[i].equals(typedWords[i])) correct++;
        }
        return ((double) correct / total) * 100.0;
    }

    public static double calculateWPM(int typedWords, long elapsedSeconds) {
        if (elapsedSeconds == 0) return 0.0;
        return typedWords / (elapsedSeconds / 60.0);
    }

    public static double calculateAverageAccuracy(List<Double> accuracies) {
        if (accuracies == null || accuracies.isEmpty()) return 0.0;
        double sum = 0.0;
        for (double acc : accuracies) sum += acc;
        return sum / accuracies.size();
    }

    // Level assignment after 5 rounds
    public static String assignLevel(double avgAccuracy) {
        if (avgAccuracy >= 90.0) return "Advanced";
        else if (avgAccuracy >= 70.0) return "Intermediate";
        else return "Beginner";
    }
    
    public static Map<Character, Integer> getMistypedLetters(String reference, String typed) {
        Map<Character, Integer> mistakes = new HashMap<>();

        int minLen = Math.min(reference.length(), typed.length());

        // Compare each character
        for (int i = 0; i < minLen; i++) {
            char refChar = reference.charAt(i);
            char typedChar = typed.charAt(i);

            if (refChar != typedChar) {
                mistakes.put(refChar, mistakes.getOrDefault(typedChar, 0) + 1);
            }
        }

        // Extra characters typed beyond reference
        if (typed.length() > reference.length()) {
            for (int i = reference.length(); i < typed.length(); i++) {
                char extraChar = typed.charAt(i);
                mistakes.put(extraChar, mistakes.getOrDefault(extraChar, 0) + 1);
            }
        }
   

    return mistakes;
}

     // Count total number of mistyped characters
    public static int getTotalMistypedChars(String reference, String typed) {
        Map<Character, Integer> detailedMistakes = getMistypedLetters(reference, typed);
        int total = 0;
        for (int count : detailedMistakes.values()) {
            total += count;
        }
    return total;
    
    }
    // Get frequently mistyped letters in this round (threshold = 2 or more mistakes)
    public static List<Character> getFrequentlyMistypedLetters(Map<Character, Integer> mistakes) {
        List<Character> frequent = new ArrayList<>();
        for (Map.Entry<Character, Integer> entry : mistakes.entrySet()) {
            if (entry.getValue() >= 2) { // adjust threshold if needed
                frequent.add(entry.getKey());
            }
        }
        return frequent;
    }
    
}
