package logic;

public class TypingLogic {
    
   public static double calculateAccuracy(String reference, String typed) {
        int correct = 0;
        int length = Math.min(reference.length(), typed.length());

        for (int i = 0; i < length; i++) {
            if (reference.charAt(i) == typed.charAt(i)) {
                correct++;
            }
        }
        return ((double) correct / reference.length()) * 100;
    }

    public static double calculateWPM(int charsTyped, long timeMillis) {
        double minutes = timeMillis / 60000.0;
        return (charsTyped / 5.0) / minutes;
    } 
}
