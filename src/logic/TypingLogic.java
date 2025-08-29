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

 // Progress trend with arrows
    public static String getProgressTrend() {
        List<SessionResult> history = getSessionHistory();
        if (history.isEmpty()) return "No sessions yet.";

        StringBuilder sb = new StringBuilder();
        sb.append("-- Progress Trend (Last ").append(history.size()).append(" sessions) ---\n");

        for (int i = 0; i < history.size(); i++) {
            SessionResult current = history.get(i);

            if (i == 0) {
                sb.append(String.format("%d. WPM: %.2f | Accuracy: %.2f%% (Starting Point)\n",
                        i + 1, current.getWpm(), current.getAccuracy()));
            } else {
                SessionResult prev = history.get(i - 1);
                String wpmTrend = current.getWpm() > prev.getWpm() ? "↑ (Improved speed)" :
                                  current.getWpm() < prev.getWpm() ? "↓ (Slower)" : "→ (No change)";

                String accTrend = current.getAccuracy() > prev.getAccuracy() ? "↑ (Improved accuracy)" :
                                  current.getAccuracy() < prev.getAccuracy() ? "↓ (Less accurate)" : "→ (Maintained)";

                sb.append(String.format("%d. WPM: %.2f %s | Accuracy: %.2f%% %s\n",
                        i + 1, current.getWpm(), wpmTrend, current.getAccuracy(), accTrend));
            }}

        return sb.toString();
    }

  // Average performance summary
    public static String getAveragePerformance() {
        List<SessionResult> history = getSessionHistory();
        if (history.isEmpty()) return "";

        double totalWpm = 0.0, totalAcc = 0.0;
        for (SessionResult s : history) {
            totalWpm += s.getWpm();
            totalAcc += s.getAccuracy();
        }

        double avgWpm = totalWpm / history.size();
        double avgAcc = totalAcc / history.size();

        String feedback;
        if (avgAcc >= 90) feedback = "Excellent consistency! Keep it up! 🚀";
        else if (avgAcc >= 70) feedback = "Good, but there's room for improvement 🙂";
        else feedback = "Focus on accuracy first before speed ⚡";

        return String.format(
                "\n-- Average of Last %d Sessions --\nAverage WPM: %.2f\nAverage Accuracy: %.2f%% → %s\n",
                history.size(), avgWpm, avgAcc, feedback);
    }

    // Full report for popup
    public static String getFullReport() {
        return getProgressTrend() + getAveragePerformance();
    }
}
