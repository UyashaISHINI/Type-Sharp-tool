/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ui;


import logic.TypingLogic;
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
/**
 *
 * @author sahanya
 */
public class TypingUI1 extends javax.swing.JFrame {

       // === Logic Variables ===
    private Map<String, List<String>> levelTexts;
    private List<Double> placementAccuracies = new ArrayList<>();
    private List<Double> levelAccuracies = new ArrayList<>();
    private List<Long[]> roundTimes = new ArrayList<>();
    private Map<Character, Integer> globalMistypedLetters = new HashMap<>();

    private int roundCount = 0;
    private String currentLevel = "Default";
    private String currentReference;
    private long startTime;
    
    public TypingUI1() {
        initComponents();
        setupLevelTexts();
        

                // Initial state
        beginnerBtn.setEnabled(false);
        intermediateBtn.setEnabled(false);
        advancedBtn.setEnabled(false);
        finishBtn.setEnabled(false);

        // Enable/Disable Finish button based on input
        inputArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void updateButton() {
                finishBtn.setEnabled(!inputArea.getText().trim().isEmpty());
            }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateButton(); }
        });
        
    }

    // ---------------- LEVEL TEXTS ----------------
    private void setupLevelTexts() {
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
    }

    // ---------------- START ROUND ----------------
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

        finishBtn.setEnabled(false);
        startBtn.setEnabled(false);
    }

    // ---------------- FINISH ROUND ----------------
    private void finishRound() {
        String typedText = inputArea.getText().trim();
        long endTime = System.currentTimeMillis();
        long elapsed = (endTime - startTime) / 1000;

        double acc = TypingLogic.calculateAccuracy(currentReference, typedText);
        //double wpm = TypingLogic.calculateWPM(typedText.split("\\s+").length, elapsed);
        int wordCount = typedText.isEmpty() ? 0 : typedText.split("\\s+").length;
        if (elapsed == 0) elapsed = 1; // prevent div by zero
        double wpm = TypingLogic.calculateWPM(wordCount, elapsed);

        // Save times
        roundTimes.add(new Long[]{startTime, endTime});

        // Save accuracy
        if (currentLevel.equals("Default")) {
            placementAccuracies.add(acc);
        } else {
            levelAccuracies.add(acc);
        }

        // Mistakes
        Map<Character, Integer> roundMistakes = TypingLogic.getMistypedLetters(currentReference, typedText);
        int totalMistakes = TypingLogic.getTotalMistypedChars(currentReference, typedText);

        for (Map.Entry<Character, Integer> entry : roundMistakes.entrySet()) {
            globalMistypedLetters.put(entry.getKey(),
                    globalMistypedLetters.getOrDefault(entry.getKey(), 0) + entry.getValue());
        }

        List<Character> frequentMistakes = TypingLogic.getFrequentlyMistypedLetters(globalMistypedLetters);

        // Show results
        resultArea.append(String.format(
            "Round %d (%s): Accuracy=%.2f%%, WPM=%.2f, Total Mistyped=%d\nStart Time: %tT, End Time: %tT\nMistyped letters this round: %s\nFrequently mistyped letters: %s\n\n",
            roundCount + 1, currentLevel, acc, wpm, totalMistakes, startTime, endTime,
            roundMistakes.keySet().toString(),
            frequentMistakes.isEmpty() ? "None" : frequentMistakes.toString()
        ));

        roundCount++;
        finishBtn.setEnabled(false);
        startBtn.setEnabled(true);

        // Placement test after 5 rounds
        if (currentLevel.equals("Default") && roundCount == 5) {
            double avg = TypingLogic.calculateAverageAccuracy(placementAccuracies);
            String level = TypingLogic.assignLevel(avg);

            StringBuilder summary = new StringBuilder("Round Times:\n");
            long totalTime = 0;
            for (int i = 0; i < roundTimes.size(); i++) {
                Long[] times = roundTimes.get(i);
                long duration = (times[1] - times[0]) / 1000;
                totalTime += duration;
                summary.append(String.format("Round %d: Start=%tT, End=%tT, Duration=%d sec\n",
                        i + 1, times[0], times[1], duration));
            }

            JOptionPane.showMessageDialog(this,
                String.format("Placement Complete! Assigned: %s\nTotal Time Spent for 5 rounds: %d seconds",
                        level, totalTime));

            if (level.equals("Beginner")) beginnerBtn.setEnabled(true);
            if (level.equals("Intermediate")) { beginnerBtn.setEnabled(true); intermediateBtn.setEnabled(true); }
            if (level.equals("Advanced")) { beginnerBtn.setEnabled(true); intermediateBtn.setEnabled(true); advancedBtn.setEnabled(true); }

            roundCount = 0;
            placementAccuracies.clear();
            roundTimes.clear();
        }
    }

    // ---------------- LEVEL SELECTION ----------------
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

        startBtn = new javax.swing.JButton();
        finishBtn = new javax.swing.JButton();
        beginnerBtn = new javax.swing.JButton();
        advancedBtn = new javax.swing.JButton();
        intermediateBtn = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        resultArea = new javax.swing.JTextArea();
        jScrollPane4 = new javax.swing.JScrollPane();
        inputArea = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        referenceArea = new javax.swing.JTextArea();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Type Sharp");
        setMinimumSize(new java.awt.Dimension(1375, 715));
        setPreferredSize(new java.awt.Dimension(1367, 702));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        startBtn.setBackground(new java.awt.Color(153, 153, 255));
        startBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        startBtn.setText("START");
        startBtn.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        startBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        startBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                startBtnActionPerformed(evt);
            }
        });
        getContentPane().add(startBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(170, 420, 180, 40));

        finishBtn.setBackground(new java.awt.Color(153, 153, 255));
        finishBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        finishBtn.setText("FINISH");
        finishBtn.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        finishBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        finishBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                finishBtnActionPerformed(evt);
            }
        });
        getContentPane().add(finishBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 410, 180, 40));

        beginnerBtn.setBackground(new java.awt.Color(204, 204, 255));
        beginnerBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        beginnerBtn.setText("BEGINNER");
        beginnerBtn.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        beginnerBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        beginnerBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                beginnerBtnActionPerformed(evt);
            }
        });
        getContentPane().add(beginnerBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 190, 230, 50));

        advancedBtn.setBackground(new java.awt.Color(102, 102, 255));
        advancedBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        advancedBtn.setText("ADVANCED");
        advancedBtn.setToolTipText("");
        advancedBtn.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        advancedBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        advancedBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                advancedBtnActionPerformed(evt);
            }
        });
        getContentPane().add(advancedBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 330, 230, 50));

        intermediateBtn.setBackground(new java.awt.Color(153, 153, 255));
        intermediateBtn.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        intermediateBtn.setText("INTERMEDIATE");
        intermediateBtn.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        intermediateBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        intermediateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                intermediateBtnActionPerformed(evt);
            }
        });
        getContentPane().add(intermediateBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(1120, 260, 230, 50));

        resultArea.setEditable(false);
        resultArea.setColumns(35);
        resultArea.setFont(new java.awt.Font("Times New Roman", 0, 19)); // NOI18N
        resultArea.setRows(9);
        resultArea.setBorder(javax.swing.BorderFactory.createEtchedBorder(javax.swing.border.EtchedBorder.RAISED));
        jScrollPane3.setViewportView(resultArea);

        getContentPane().add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 480, 1060, 180));

        inputArea.setColumns(35);
        inputArea.setFont(new java.awt.Font("Times New Roman", 0, 19)); // NOI18N
        inputArea.setRows(9);
        jScrollPane4.setViewportView(inputArea);

        getContentPane().add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(590, 190, -1, -1));

        referenceArea.setEditable(false);
        referenceArea.setColumns(35);
        referenceArea.setFont(new java.awt.Font("Times New Roman", 0, 19)); // NOI18N
        referenceArea.setRows(9);
        jScrollPane2.setViewportView(referenceArea);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 190, -1, -1));

        jLabel2.setFont(new java.awt.Font("Perpetua Titling MT", 3, 75)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("TYPE SHARP");
        jLabel2.setToolTipText("");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 40, 560, 120));

        jLabel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/ui/bg.png"))); // NOI18N
        jLabel1.setBorder(new javax.swing.border.MatteBorder(null));
        jLabel1.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jLabel1.setMaximumSize(new java.awt.Dimension(1367, 702));
        jLabel1.setMinimumSize(new java.awt.Dimension(1367, 702));
        jLabel1.setPreferredSize(new java.awt.Dimension(1367, 702));
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1370, 690));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void finishBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_finishBtnActionPerformed
        finishRound();
    }//GEN-LAST:event_finishBtnActionPerformed

    private void startBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_startBtnActionPerformed
        startRound();
    }//GEN-LAST:event_startBtnActionPerformed

    private void beginnerBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_beginnerBtnActionPerformed
        selectLevel("Beginner");
    }//GEN-LAST:event_beginnerBtnActionPerformed

    private void intermediateBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_intermediateBtnActionPerformed
        selectLevel("Intermediate");
    }//GEN-LAST:event_intermediateBtnActionPerformed

    private void advancedBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_advancedBtnActionPerformed
        selectLevel("Advanced");
    }//GEN-LAST:event_advancedBtnActionPerformed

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
            java.util.logging.Logger.getLogger(TypingUI1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TypingUI1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TypingUI1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TypingUI1.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new TypingUI1().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton advancedBtn;
    private javax.swing.JButton beginnerBtn;
    private javax.swing.JButton finishBtn;
    private javax.swing.JTextArea inputArea;
    private javax.swing.JButton intermediateBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JTextArea referenceArea;
    private javax.swing.JTextArea resultArea;
    private javax.swing.JButton startBtn;
    // End of variables declaration//GEN-END:variables
}
