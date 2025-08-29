package logic;

import java.util.*;
import java.util.Map;

public class TypingLogic {
    
    // Queue to hold session results
    private static Queue<SessionResult> sessionQueue = new LinkedList<>();
    
// Record a new session into the queue (keep only last 5 sessions)
    public static void recordSession(double wpm, double accuracy) {
        sessionQueue.offer(new SessionResult(wpm, accuracy));
        // Remove oldest if queue size exceeds 5
        while (sessionQueue.size() > 5) {
            sessionQueue.poll();
        }
    }
    // Get full session history
    public static List<SessionResult> getSessionHistory() {
        return new ArrayList<>(sessionQueue);
    }

    // Clear history if needed
    public static void clearHistory() {
        sessionQueue.clear();
    }
    // Word-based accuracy
    public static double calculateAccuracy(String reference, String typed) {
        String[] refWords = reference.trim().split("\\s+");
        String[] typedWords = typed.trim().split("\\s+");

        int correct = 0;
        int total = refWords.length;

        int r = 0, t = 0;
        while (r < refWords.length && t < typedWords.length) {
            if (refWords[r].equals(typedWords[t])) {
                correct++;
                r++;
                t++;
            } else {
                r++; // skip reference word if not matched
            }
        }

        return ((double) correct / total) * 100.0;
    }
    
    //word per minute
    public static double calculateWPM(int typedWords, long elapsedSeconds) {
        if (elapsedSeconds == 0) return 0.0;
        return typedWords / (elapsedSeconds / 60.0);
    }

    //Average accuracy after all rounds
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

    String[] refWords = reference.trim().split("\\s+");
    String[] typedWords = typed.trim().split("\\s+");

    int r = 0, t = 0;
    while (r < refWords.length && t < typedWords.length) {
        String refWord = refWords[r];
        String typedWord = typedWords[t];

        int minLen = Math.min(refWord.length(), typedWord.length());
        for (int i = 0; i < minLen; i++) {
            if (refWord.charAt(i) != typedWord.charAt(i)) {
                mistakes.put(refWord.charAt(i), mistakes.getOrDefault(refWord.charAt(i), 0) + 1);
            }
        }

        // Extra characters in reference (missed letters)
        for (int i = minLen; i < refWord.length(); i++) {
            mistakes.put(refWord.charAt(i), mistakes.getOrDefault(refWord.charAt(i), 0) + 1);
        }

        // Extra characters in typed word (additional letters typed)
        for (int i = minLen; i < typedWord.length(); i++) {
            mistakes.put(typedWord.charAt(i), mistakes.getOrDefault(typedWord.charAt(i), 0) + 1);
        }

        r++;
        t++;
    }

    // Remaining letters in reference (missed words)
    while (r < refWords.length) {
        for (char c : refWords[r].toCharArray()) {
            mistakes.put(c, mistakes.getOrDefault(c, 0) + 1);
        }
        r++;
    }

    // Remaining letters in typed (extra words typed)
    while (t < typedWords.length) {
        for (char c : typedWords[t].toCharArray()) {
            mistakes.put(c, mistakes.getOrDefault(c, 0) + 1);
        }
        t++;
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

// Show trend with meaningful messages
public static String getProgressTrend() {
    List<SessionResult> history = getSessionHistory();
    if (history.isEmpty()) return "No sessions yet.";

    StringBuilder sb = new StringBuilder();
    sb.append("\n-- Progress Trend (Last ").append(history.size()).append(" sessions) ---\n");

    for (int i = 0; i < history.size(); i++) {
        SessionResult current = history.get(i);

        if (i == 0) {
            sb.append((i + 1)).append(". WPM: ").append(String.format("%.2f", current.getWpm()))
              .append("  | Accuracy: ").append(String.format("%.2f", current.getAccuracy())).append("% ")
              .append("(Starting Point)").append("\n");
        } else {
            SessionResult prev = history.get(i - 1);

            // WPM trend
            String wpmTrend;
            if (current.getWpm() > prev.getWpm())
                wpmTrend = "↑ (Improved speed)";
            else if (current.getWpm() < prev.getWpm())
                wpmTrend = "↓ (Slower than before)";
            else
                wpmTrend = "→ (No change)";

            // Accuracy trend
            String accTrend;
            if (current.getAccuracy() > prev.getAccuracy())
                accTrend = "↑ (Improved accuracy)";
            else if (current.getAccuracy() < prev.getAccuracy())
                accTrend = "↓ (Less accurate)";
            else
                accTrend = "→ (Maintained)";

            sb.append((i + 1)).append(". WPM: ").append(String.format("%.2f", current.getWpm()))
              .append(" ").append(wpmTrend)
              .append(" | Accuracy: ").append(String.format("%.2f", current.getAccuracy())).append("% ")
              .append(accTrend).append("\n");
        }
    }

    return sb.toString();
}
}

