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
    // Error statistics: Detailed mistyped letters with positions
public static Map<Character, List<Integer>> getDetailedMistypedLetters(String reference, String typed) {
    Map<Character, List<Integer>> mistakes = new HashMap<>();

    int minLen = Math.min(reference.length(), typed.length());

    // Compare each character
    for (int i = 0; i < minLen; i++) {
        char refChar = reference.charAt(i);
        char typedChar = typed.charAt(i);

        if (refChar != typedChar) {
            mistakes.computeIfAbsent(refChar, k -> new ArrayList<>()).add(i + 1); // positions start from 1
        }
    }

    // Count extra characters typed beyond reference
    if (typed.length() > reference.length()) {
        for (int i = reference.length(); i < typed.length(); i++) {
            char extraChar = typed.charAt(i);
            mistakes.computeIfAbsent(extraChar, k -> new ArrayList<>()).add(i + 1);
        }
    }

    return mistakes;
}

// Count total number of mistyped characters
public static int getTotalMistypedChars(String reference, String typed) {
    Map<Character, List<Integer>> detailedMistakes = getDetailedMistypedLetters(reference, typed);
    int total = 0;
    for (List<Integer> positions : detailedMistakes.values()) {
        total += positions.size();
    }
    return total;
}
}
