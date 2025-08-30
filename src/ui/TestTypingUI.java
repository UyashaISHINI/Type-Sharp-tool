package ui;

import model.LinkedListInput;
import model.SessionHistory;
import logic.TypingLogic;
import logic.SessionResult;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.text.StyledDocument;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.Color;


public class TestTypingUI extends javax.swing.JFrame {

    private JTextArea referenceArea, resultArea;
    //new
    private JTextPane inputArea;
    private JButton startBtn, finishBtn, historyBtn, beginnerBtn, intermediateBtn, advancedBtn;

    private Map<String, List<String>> levelTexts;
    private List<Double> placementAccuracies = new ArrayList<>();
    private List<Double> levelAccuracies = new ArrayList<>();
    private int roundCount = 0;
    private String currentLevel = "Default";
    private String currentReference;
    private long startTime;
    
    //new
    private int correctKeystrokes = 0;
    private int incorrectKeystrokes = 0;
    
    //store start & end times for each round
    private List<Long[]> roundTimes = new ArrayList<>();
    private Map<Character, Integer> globalMistypedLetters = new HashMap<>();
    private String highestUnlockedLevel = "Beginner";
    
    private JButton createStyledButton(String text, java.awt.Color bgColor) {
    JButton button = new JButton(text);
    button.setFocusPainted(false); // remove border
    button.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
    button.setBackground(bgColor);
    button.setForeground(java.awt.Color.WHITE);
    button.setBorder(new javax.swing.border.LineBorder(bgColor.darker(), 2, true)); // rounded edges
    button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    button.setOpaque(true);
    button.setPreferredSize(new Dimension(150, 50)); // width=150, height=50
    button.setFont(new Font("Segoe UI", Font.BOLD, 18));

    return button;
    }
         
    public TestTypingUI() {
        setTitle("Typing Practice");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Reference + Input areas
        referenceArea = new JTextArea(4, 40);
        referenceArea.setEditable(false);
        inputArea = new JTextPane();
        inputArea.setPreferredSize(new Dimension(400, 100));
        resultArea = new JTextArea(8,40);
        resultArea.setEditable(false);

        startBtn = createStyledButton("Start", new java.awt.Color(76, 175, 80));         // Green
        finishBtn = createStyledButton("Finish", new java.awt.Color(244, 67, 54));       // Red
        beginnerBtn = createStyledButton("Beginner", new java.awt.Color(33, 150, 243));  // Blue
        intermediateBtn = createStyledButton("Intermediate", new java.awt.Color(255, 152, 0)); // Orange
        advancedBtn = createStyledButton("Advanced", new java.awt.Color(156, 39, 176));  // Purple
        historyBtn = createStyledButton("Show History", new java.awt.Color(70, 130, 180)); 
        
        // Initially disable level buttons plus finish btn
        beginnerBtn.setEnabled(false);
        intermediateBtn.setEnabled(false);
        advancedBtn.setEnabled(false);
        finishBtn.setEnabled(false);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlPanel.add(startBtn);
        controlPanel.add(finishBtn);

        JPanel levelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        levelPanel.add(beginnerBtn);
        levelPanel.add(intermediateBtn);
        levelPanel.add(advancedBtn);
        levelPanel.add(historyBtn);

        topPanel.add(controlPanel);
        topPanel.add(levelPanel);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(referenceArea), BorderLayout.WEST);
        add(new JScrollPane(inputArea), BorderLayout.CENTER);
        add(new JScrollPane(resultArea), BorderLayout.SOUTH);


        // Sample texts
        levelTexts = new HashMap<>();
        levelTexts.put("Default", Arrays.asList(
                "The flowers bloom in the garden.",
                "The rain falls gently on the roof.",
                "He likes to garden in his free time.",
                "They often have game nights with their friends.",
                "The statue is a symbol of freedom and democracy."
        ));
        levelTexts.put("Beginner", Arrays.asList(
                "They can accelerate from 0 to 60 miles per hour in just a few seconds.",
                "It has three volcanic cones: Kibo, Mawenzi, and Shira.",
                "They are also known for their bright, iridescent feathers.",
                "They also lay the largest eggs of any bird species.",
                "Its thick atmosphere traps heat in a runaway greenhouse effect."
        ));
        levelTexts.put("Intermediate", Arrays.asList(
               "Honeybees play a vital role in pollinating flowers and crops, which is essential for food production.",
                "Water covers about 71% of the Earth's surface, with most of this water found in the oceans.",
                "Oceans are home to a vast array of marine life and play a critical role in regulating the planet's climate.",
                "They also provide resources and livelihoods for millions of people.",
                "A group of dolphins is called a pod."
        ));
        levelTexts.put("Advanced", Arrays.asList(
                "Max is an energetic dog who loves to play fetch in the park. He runs fast and always brings the ball back with a wagging tail.",
                "Elephants have excellent memories. They can remember the locations of water sources even after many years.",
                "The Amazon Rainforest is vast. It covers over 2.1 million square miles and produces about 20% of the world's oxygen.",
                "Approximately 30% of the Earth's land surface is covered by forests. These forests are vital for absorbing carbon dioxide.",
                "Eagles cannot swim, but they are excellent fliers. They can soar at altitudes of up to 10,000 feet and reach speeds of 100 miles per hour."   
        ));

        // Actions
        startBtn.addActionListener(e -> startRound());
        finishBtn.addActionListener(e -> finishRound());
        historyBtn.addActionListener(e -> showHistoryPopup());
        beginnerBtn.addActionListener(e -> selectLevel("Beginner"));
        intermediateBtn.addActionListener(e -> selectLevel("Intermediate"));
        advancedBtn.addActionListener(e -> selectLevel("Advanced"));
        
        
         // Enable/Disable Finish button based on input
        inputArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void updateButton() {
                String text = inputArea.getText().trim();
                finishBtn.setEnabled(!text.isEmpty()); // only enable if not empty
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
        });
 
        setVisible(true);
    }

    private void startRound() {
        
        // Also reset the input text
        inputArea.setText("");
        StyledDocument doc = inputArea.getStyledDocument();
        SimpleAttributeSet defaultAttr = new SimpleAttributeSet();
        StyleConstants.setForeground(defaultAttr, Color.BLACK);

        // Reset all styles
        doc.setCharacterAttributes(0, doc.getLength(), defaultAttr, true);

        // Force caret typing color to black
        inputArea.setCharacterAttributes(defaultAttr, true);

        List<String> texts = levelTexts.get(currentLevel);
        if (roundCount >= texts.size()) {
            JOptionPane.showMessageDialog(this, "All tests done for " + currentLevel);
            return;
        }
        currentReference = texts.get(roundCount);
        referenceArea.setText(currentReference);
        inputArea.setText("");
        startTime = System.currentTimeMillis();
        
        // Enable Finish button and disable Start button(when not empty)
        finishBtn.setEnabled(false);
        startBtn.setEnabled(false);
        
        inputArea.requestFocus();
    }

   
    private void finishRound() {
    String typedText = inputArea.getText().trim();
    long endTime = System.currentTimeMillis(); 
    long elapsed = (endTime - startTime) / 1000;
    
    //new
    // Reset counters for each round
    correctKeystrokes = 0;
    incorrectKeystrokes = 0;
    // Count correct vs incorrect keystrokes
    int minLength = Math.min(currentReference.length(), typedText.length());
    for (int i = 0; i < minLength; i++) {
        char targetChar = currentReference.charAt(i);
        char typedChar = typedText.charAt(i);

        if (typedChar == targetChar) {
            correctKeystrokes++;
        } else {
            incorrectKeystrokes++;
        }
    }

    // Handle missing characters (user typed less than reference)
    if (typedText.length() < currentReference.length()) {
        incorrectKeystrokes += (currentReference.length() - typedText.length());
    }

    // Handle extra characters (user typed more than reference)
    if (typedText.length() > currentReference.length()) {
        incorrectKeystrokes += (typedText.length() - currentReference.length());
    }

    // Accuracy and WPM
    double acc = TypingLogic.calculateAccuracy(currentReference, typedText);
    double wpm = TypingLogic.calculateWPM(typedText.split("\\s+").length, elapsed);
    
    //new
    // push result to queue
    TypingLogic.recordSession(wpm, acc);

    //save round start & end time
    roundTimes.add(new Long[]{startTime, endTime});
    // Save accuracy for placement regardless of current level
    placementAccuracies.add(acc);

    
      // Mistyped letters calculation
    Map<Character, Integer> roundMistakes = TypingLogic.getMistypedLetters(currentReference, typedText);
    int totalMistakes = TypingLogic.getTotalMistypedChars(currentReference, typedText);        

    // Update global mistakes
    for (Map.Entry<Character, Integer> entry : roundMistakes.entrySet()) {
        globalMistypedLetters.put(entry.getKey(),
                globalMistypedLetters.getOrDefault(entry.getKey(), 0) + entry.getValue());
    }
        
    List<Character> frequentMistakes = TypingLogic.getFrequentlyMistypedLetters(globalMistypedLetters);
        
    // Convert to string for display
    String roundMistakesStr = roundMistakes.keySet().toString();
    String frequentStr = frequentMistakes.isEmpty() ? "None" : frequentMistakes.toString();

    // Show round result with start & end time
    resultArea.append(String.format(
    "Round %d (%s): Accuracy=%.2f%%, WPM=%.2f, Total Mistyped=%d\n"+"Correct Keystrokes=%d, Incorrect Keystrokes=%d\n"+"Start Time: %tT, End Time: %tT\nMistyped letters this round: %s\nFrequently mistyped letters: %s\n\n",
    roundCount + 1, currentLevel, acc, wpm, totalMistakes,correctKeystrokes, incorrectKeystrokes, startTime, endTime, roundMistakesStr, frequentStr
    ));
    //new
    highlightMistakes(currentReference, typedText);

    roundCount++;
    
    // Disable Finish button and enable Start button after round ends
    finishBtn.setEnabled(false);
    startBtn.setEnabled(true);

    // Placement test logic
    //start and end time
    if (roundCount == 5) {
    double avg = TypingLogic.calculateAverageAccuracy(placementAccuracies);
    String level = TypingLogic.assignLevel(avg);

    // Show start & end times
    StringBuilder summary = new StringBuilder("Round Times:\n");
    for (int i = 0; i < roundTimes.size(); i++) {
        Long[] times = roundTimes.get(i);
        long duration = (times[1] - times[0]) / 1000;
        summary.append(String.format("Round %d: Start=%tT, End=%tT, Duration=%d sec\n",
                i + 1, times[0], times[1], duration));
    }
    
    // Calculate total time for all 5 rounds
    long totalTime = 0;
    for (Long[] times : roundTimes) {
        totalTime += (times[1] - times[0]) / 1000;
    }

    JOptionPane.showMessageDialog(this,
        String.format("Placement Complete! Assigned: %s\nTotal Time Spent for 5 rounds: %d seconds", level, totalTime)
    );
    
    List<Double> currentAccuracies;
    if (currentLevel.equals("Default")) {
        currentAccuracies = placementAccuracies;
    } else {
        currentAccuracies = levelAccuracies;
    }

    double avgCurrent = TypingLogic.calculateAverageAccuracy(currentAccuracies);
    String assignedLevel = TypingLogic.assignLevel(avg);

    // Update highestUnlockedLevel if assignedLevel is higher
    if (assignedLevel.equals("Intermediate") && highestUnlockedLevel.equals("Beginner")) {
        highestUnlockedLevel = "Intermediate";
    } else if (assignedLevel.equals("Advanced")) {
        highestUnlockedLevel = "Advanced";
    }

    // Unlock buttons based on highestUnlockedLevel
    beginnerBtn.setEnabled(true); // always enabled once unlocked
    if (highestUnlockedLevel.equals("Intermediate") || highestUnlockedLevel.equals("Advanced")) {
        intermediateBtn.setEnabled(true);
    }
    if (highestUnlockedLevel.equals("Advanced")) {
        advancedBtn.setEnabled(true);
    }
    
    //new// After placement, disable Start until a level is selected
    startBtn.setEnabled(false);

    // reset for next level
    roundCount = 0;
    placementAccuracies.clear();
    roundTimes.clear();
    }

    }
    
    // --- Show history in popup instead of resultArea ---
    private void showHistoryPopup() {
        String report = TypingLogic.getFullReport();
        JOptionPane.showMessageDialog(this, report, "Session History & Progress", JOptionPane.INFORMATION_MESSAGE);
    }
    
    //new
    //highlight wrongly typed letter in red
    private void highlightMistakes(String reference, String typed) {
    StyledDocument doc = inputArea.getStyledDocument();
    SimpleAttributeSet correctStyle = new SimpleAttributeSet();
    StyleConstants.setForeground(correctStyle, Color.BLACK);
    SimpleAttributeSet wrongStyle = new SimpleAttributeSet();
    StyleConstants.setForeground(wrongStyle, Color.RED);

    try {
        // Reset everything to black first
        doc.setCharacterAttributes(0, doc.getLength(), correctStyle, true);

        int minLen = Math.min(reference.length(), typed.length());

        for (int i = 0; i < minLen; i++) {
            if (typed.charAt(i) != reference.charAt(i)) {
                // Only apply red style for the wrong character
                doc.setCharacterAttributes(i, 1, wrongStyle, true);
            }
        }

        // Highlight missing characters as underscores in red
        if (typed.length() < reference.length()) {
            String missing = reference.substring(typed.length()).replaceAll(".", "_");
            doc.insertString(doc.getLength(), missing, wrongStyle);
        }

    } catch (javax.swing.text.BadLocationException e) {
        e.printStackTrace();
    }
}
   
     private void showAveragePerformance() {
        List<SessionResult> history = TypingLogic.getSessionHistory();
        if (!history.isEmpty()) {
            double avgWpm = history.stream().mapToDouble(SessionResult::getWpm).average().orElse(0.0);
            double avgAcc = history.stream().mapToDouble(SessionResult::getAccuracy).average().orElse(0.0);

            String feedback;
            if (avgAcc >= 95) feedback = "Excellent consistency! Keep it up!";
            else if (avgAcc >= 80) feedback = "Good accuracy, but can improve further.";
            else feedback = "Work on accuracy, slow down if needed.";

            resultArea.append(String.format(
                    "\n--- Average of Last %d Sessions ---\nAverage WPM: %.2f\nAverage Accuracy: %.2f%% → %s\n",
                    history.size(), avgWpm, avgAcc, feedback
            ));
        }
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 654, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
     private void selectLevel(String level) {
        currentLevel = level;
        roundCount = 0;
        levelAccuracies.clear();
        JOptionPane.showMessageDialog(this, "Now playing: " + level + " Level");
        //new
        startBtn.setEnabled(true);
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new TestTypingUI().setVisible(true));
    }
}
    


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

