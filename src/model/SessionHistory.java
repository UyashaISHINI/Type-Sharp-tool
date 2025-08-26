package model;

import java.util.LinkedList;
import java.util.Queue;

public class SessionHistory {
   private Queue<String> history;
    private int maxSize;

    public SessionHistory(int maxSize) {
        this.maxSize = maxSize;
        this.history = new LinkedList<>();
    }

    public void addSession(String result) {
        if (history.size() == maxSize) {
            history.poll(); // remove oldest
        }
        history.add(result);
    }

    public Queue<String> getHistory() {
        return history;
    } 
}
