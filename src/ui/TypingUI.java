package ui;

import model.LinkedListInput;
import model.SessionHistory;
import logic.TypingLogic;
import java.awt.event.*;
import javax.swing.*;
import java.util.List;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;


public class TypingUI extends javax.swing.JFrame {

     private JTextArea referenceArea, inputArea, resultArea;
    private JButton startBtn, finishBtn, beginnerBtn, intermediateBtn, advancedBtn;

    private Map<String, List<String>> levelTexts;
    private List<Double> placementAccuracies = new ArrayList<>();
    private List<Double> levelAccuracies = new ArrayList<>();
    private int roundCount = 0;
    private String currentLevel = "Default";
    private String currentReference;
    private long startTime;
    
    public TypingUI() {
        setTitle("Typing Practice");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Reference + Input areas
        referenceArea = new JTextArea(4, 40);
        referenceArea.setEditable(false);
        inputArea = new JTextArea(4, 40);
        resultArea = new JTextArea(6, 40);
        resultArea.setEditable(false);

        // Buttons
        startBtn = new JButton("Start");
        finishBtn = new JButton("Finish");
        beginnerBtn = new JButton("Beginner");
        intermediateBtn = new JButton("Intermediate");
        advancedBtn = new JButton("Advanced");

        // Initially disable level buttons
        beginnerBtn.setEnabled(false);
        intermediateBtn.setEnabled(false);
        advancedBtn.setEnabled(false);

        JPanel topPanel = new JPanel();
        topPanel.add(startBtn);
        topPanel.add(finishBtn);
        topPanel.add(beginnerBtn);
        topPanel.add(intermediateBtn);
        topPanel.add(advancedBtn);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(referenceArea), BorderLayout.WEST);
        add(new JScrollPane(inputArea), BorderLayout.CENTER);
        add(new JScrollPane(resultArea), BorderLayout.SOUTH);

        // Sample texts
        levelTexts = new HashMap<>();
        levelTexts.put("Default", Arrays.asList(
                "This is a placement test sample one.",
                "Typing test round two is ready.",
                "Practice typing quickly with accuracy.",
                "Fourth placement round text is here.",
                "Last default test for placement."
        ));
        levelTexts.put("Beginner", Arrays.asList(
                "The cat sat on the mat.",
                "Dogs love to play outside.",
                "Simple words for beginner typing.",
                "Short and easy practice sentences.",
                "Typing is fun and useful."
        ));
        levelTexts.put("Intermediate", Arrays.asList(
                "Typing skills improve with consistent practice.",
                "Intermediate level requires more accuracy.",
                "Words per minute should steadily increase.",
                "Typing longer sentences can be challenging.",
                "Focus on both speed and accuracy now."
        ));
        levelTexts.put("Advanced", Arrays.asList(
                "Pro level typing involves long complex sentences.",
                "Accuracy above ninety percent is required here.",
                "Advanced typing prepares you for coding tasks.",
                "Fast and accurate typing is a powerful skill.",
                "Practice consistently to achieve mastery."
        ));

        // Actions
        startBtn.addActionListener(e -> startRound());
        finishBtn.addActionListener(e -> finishRound());
        beginnerBtn.addActionListener(e -> selectLevel("Beginner"));
        intermediateBtn.addActionListener(e -> selectLevel("Intermediate"));
        advancedBtn.addActionListener(e -> selectLevel("Advanced"));

        setVisible(true);
    }

    private void startRound() {
        List<String> texts = levelTexts.get(currentLevel);
        if (roundCount >= texts.size()) {
            JOptionPane.showMessageDialog(this, "All tests done for " + currentLevel);
            return;
        }
        currentReference = texts.get(roundCount);
        referenceArea.setText(currentReference);
        inputArea.setText("");
        startTime = System.currentTimeMillis();
    }

    private void finishRound() {
        String typedText = inputArea.getText().trim();
        long elapsed = (System.currentTimeMillis() - startTime) / 1000;
        double acc = TypingLogic.calculateAccuracy(currentReference, typedText);
        double wpm = TypingLogic.calculateWPM(typedText.split("\\s+").length, elapsed);

        if (currentLevel.equals("Default")) {
            placementAccuracies.add(acc);
        } else {
            levelAccuracies.add(acc);
        }

        resultArea.append(String.format(
                "Round %d (%s): Accuracy=%.2f%%, WPM=%.2f\n",
                roundCount + 1, currentLevel, acc, wpm
        ));

        roundCount++;

        if (currentLevel.equals("Default") && roundCount == 5) {
            double avg = TypingLogic.calculateAverageAccuracy(placementAccuracies);
            String level = TypingLogic.assignLevel(avg);
            JOptionPane.showMessageDialog(this, "Placement Complete! Assigned: " + level);

            if (level.equals("Beginner")) beginnerBtn.setEnabled(true);
            if (level.equals("Intermediate")) {
                beginnerBtn.setEnabled(true);
                intermediateBtn.setEnabled(true);
            }
            if (level.equals("Advanced")) {
                beginnerBtn.setEnabled(true);
                intermediateBtn.setEnabled(true);
                advancedBtn.setEnabled(true);
            }
            roundCount = 0;
        }

        if (!currentLevel.equals("Default") && roundCount == 5) {
            double avg = TypingLogic.calculateAverageAccuracy(levelAccuracies);
            if (currentLevel.equals("Beginner") && avg >= 70.0) {
                intermediateBtn.setEnabled(true);
                JOptionPane.showMessageDialog(this, "Unlocked Intermediate!");
            }
            if (currentLevel.equals("Intermediate") && avg >= 90.0) {
                advancedBtn.setEnabled(true);
                JOptionPane.showMessageDialog(this, "Unlocked Advanced!");
            }
            roundCount = 0;
            levelAccuracies.clear();
        }
    }

    private void selectLevel(String level) {
        currentLevel = level;
        roundCount = 0;
        levelAccuracies.clear();
        JOptionPane.showMessageDialog(this, "Now playing: " + level + " Level");
    }

    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TypingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TypingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TypingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TypingUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TypingUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
