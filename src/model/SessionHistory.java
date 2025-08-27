package model;

import java.util.ArrayList;
import java.util.List;

public class SessionHistory {

    private List<String> sessions;
    private int maxSessions;

    public SessionHistory(int maxSessions) {
        this.maxSessions = maxSessions;
        sessions = new ArrayList<>();
    }

    public void addSession(String result) {
        if (sessions.size() >= maxSessions) sessions.remove(0);
        sessions.add(result);
    }

    public List<String> getHistory() { return new ArrayList<>(sessions); }

    public boolean isFull() { return sessions.size() >= maxSessions; }
}
