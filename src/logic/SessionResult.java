/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package logic;

/**
 *
 * @author Lithuni Munasinghe
 */
public class SessionResult {
      private double wpm;
    private double accuracy;

    public SessionResult(double wpm, double accuracy) {
        this.wpm = wpm;
        this.accuracy = accuracy;
    }

    public double getWpm() {
        return wpm;
    }

    public double getAccuracy() {
        return accuracy;
    }

    @Override
    public String toString() {
        return "WPM: " + wpm + ", Accuracy: " + accuracy + "%";
    }
}
