package model;

public class UserProgress {
    private int currentRound;
    private int totalRounds;
    private double totalAccuracy;
    private double totalWPM;

    public UserProgress(int totalRounds) {
        this.totalRounds = totalRounds;
        this.currentRound = 0;
        this.totalAccuracy = 0;
        this.totalWPM = 0;
    }

    public void recordRound(double accuracy, double wpm) {
        totalAccuracy += accuracy;
        totalWPM += wpm;
        currentRound++;
    }

    public boolean isCompleted() {
        return currentRound >= totalRounds;
    }

    public String assignLevel() {
        double avgAccuracy = totalAccuracy / totalRounds;
        double avgWPM = totalWPM / totalRounds;

        if (avgWPM > 60 && avgAccuracy > 90) return "Expert";
        else if (avgWPM > 40 && avgAccuracy > 80) return "Hard";
        else return "Easy";
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public int getTotalRounds() {
        return totalRounds;
    }
}
