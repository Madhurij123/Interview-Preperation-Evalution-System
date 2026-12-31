package com.interview;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * GUI for the existing Interview Preparation System.
 * Uses the existing DBConnection class and existing MySQL tables.
 * Do not replace InterviewSystem.java or change the database schema.
 */
public class InterviewSystemGUI extends JFrame {
    private static final Color NAVY = new Color(24, 32, 58);
    private static final Color PURPLE = new Color(104, 78, 220);
    private static final Color BG = new Color(246, 247, 252);
    private static final Color INK = new Color(38, 45, 67);
    private static final Color MUTED = new Color(112, 120, 140);
    private static final Color GREEN = new Color(28, 145, 96);
    private static final Color RED = new Color(202, 65, 78);

    private final CardLayout layout = new CardLayout();
    private final JPanel pages = new JPanel(layout);

    private JComboBox<Role> roleBox;
    private JLabel questionCounter;
    private JLabel progressText;
    private JProgressBar progress;
    private JLabel topicLabel;
    private JLabel questionLabel;
    private JLabel feedbackLabel;
    private JLabel explanationLabel;
    private JPanel optionsPanel;
    private ButtonGroup answerGroup;
    private JButton nextButton;

    private final JLabel resultSummary = new JLabel(" ");
    private final JPanel topicResults = new JPanel();
    private final JLabel saveStatus = new JLabel(" ");
    private final List<Question> questions = new ArrayList<>();
    private final Map<String, int[]> topicStats = new LinkedHashMap<>();

    private Role activeRole;
    private int questionIndex;
    private int score;
    private boolean answered;
    private String selectedAnswer = "";

    public InterviewSystemGUI() {
        setTitle("Interview Preparation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(820, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        pages.setBackground(BG);
        pages.add(buildHomePage(), "HOME");
        pages.add(buildQuizPage(), "QUIZ");
        pages.add(buildResultsPage(), "RESULTS");
        add(pages, BorderLayout.CENTER);

        loadRoles();
        layout.show(pages, "HOME");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Interview Preparation System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Practice  •  Evaluate  •  Improve");
        subtitle.setForeground(new Color(207, 213, 232));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));

        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);

        JLabel tech = new JLabel("JAVA  |  JDBC  |  MYSQL");
        tech.setOpaque(true);
        tech.setBackground(new Color(54, 63, 96));
        tech.setForeground(Color.WHITE);
        tech.setFont(new Font("SansSerif", Font.BOLD, 11));
        tech.setBorder(new EmptyBorder(10, 13, 10, 13));

        header.add(titles, BorderLayout.WEST);
        header.add(tech, BorderLayout.EAST);
        return header;
    }

    private JPanel buildHomePage() {
        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 28, 28, 28));

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(34, 38, 34, 38));
        card.setPreferredSize(new Dimension(620, 425));

        JLabel tag = label("WELCOME TO YOUR PRACTICE SPACE", PURPLE, 12, true);
        JLabel heading = label("Ready to test your skills?", INK, 27, true);
        JLabel desc = new JLabel("<html><div style='width:480px'>Choose a job role, answer the questions, "
                + "and review your score with topic-wise improvement suggestions.</div></html>");
        desc.setForeground(MUTED);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JLabel roleCaption = label("SELECT JOB ROLE", INK, 12, true);
        roleBox = new JComboBox<>();
        roleBox.setFont(new Font("SansSerif", Font.PLAIN, 15));
        roleBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        roleBox.setBackground(Color.WHITE);

        JButton start = button("Start Assessment  →", PURPLE);
        start.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        start.addActionListener(e -> startAssessment());

        JLabel note = label("Your assessment result will be saved in your existing MySQL database.",
                MUTED, 12, false);

        card.add(tag);
        card.add(Box.createVerticalStrut(12));
        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(desc);
        card.add(Box.createVerticalStrut(28));
        card.add(roleCaption);
        card.add(Box.createVerticalStrut(8));
        card.add(roleBox);
        card.add(Box.createVerticalStrut(18));
        card.add(start);
        card.add(Box.createVerticalStrut(15));
        card.add(note);

        page.add(card);
        return page;
    }

    private JPanel buildQuizPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(25, 34, 28, 34));

        JPanel progressArea = new JPanel(new BorderLayout(8, 8));
        progressArea.setOpaque(false);
        questionCounter = label("QUESTION 1", PURPLE, 12, true);
        progressText = label("0% completed", MUTED, 12, false);
        progressText.setHorizontalAlignment(SwingConstants.RIGHT);
        JPanel progressLabels = new JPanel(new BorderLayout());
        progressLabels.setOpaque(false);
        progressLabels.add(questionCounter, BorderLayout.WEST);
        progressLabels.add(progressText, BorderLayout.EAST);

        progress = new JProgressBar(0, 100);
        progress.setForeground(PURPLE);
        progress.setBackground(new Color(226, 229, 240));
        progress.setPreferredSize(new Dimension(100, 8));
        progressArea.add(progressLabels, BorderLayout.NORTH);
        progressArea.add(progress, BorderLayout.SOUTH);

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(27, 30, 24, 30));

        topicLabel = label("TOPIC", PURPLE, 12, true);
        questionLabel = label("", INK, 21, true);
        feedbackLabel = label(" ", MUTED, 13, true);
        explanationLabel = label(" ", MUTED, 13, false);

        optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(topicLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(questionLabel);
        card.add(Box.createVerticalStrut(23));
        card.add(optionsPanel);
        card.add(Box.createVerticalStrut(13));
        card.add(feedbackLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(explanationLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        JButton home = button("← Back to Home", new Color(230, 233, 243));
        home.setForeground(INK);
        home.addActionListener(e -> layout.show(pages, "HOME"));
        nextButton = button("Submit Answer  →", PURPLE);
        nextButton.addActionListener(e -> handleAnswer());
        bottom.add(home, BorderLayout.WEST);
        bottom.add(nextButton, BorderLayout.EAST);

        page.add(progressArea, BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel buildResultsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(BG);
        page.setBorder(new EmptyBorder(28, 34, 28, 34));

        JPanel card = whiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel heading = label("Assessment complete!", INK, 27, true);
        resultSummary.setForeground(PURPLE);
        resultSummary.setFont(new Font("SansSerif", Font.BOLD, 18));
        resultSummary.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel gapHeading = label("TOPIC-WISE SKILL GAP ANALYSIS", INK, 13, true);
        topicResults.setOpaque(false);
        topicResults.setLayout(new BoxLayout(topicResults, BoxLayout.Y_AXIS));
        topicResults.setAlignmentX(Component.LEFT_ALIGNMENT);

        saveStatus.setForeground(GREEN);
        saveStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        saveStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(resultSummary);
        card.add(Box.createVerticalStrut(25));
        card.add(gapHeading);
        card.add(Box.createVerticalStrut(12));
        card.add(topicResults);
        card.add(Box.createVerticalStrut(18));
        card.add(saveStatus);

        JButton again = button("Choose Another Role  →", PURPLE);
        again.addActionListener(e -> {
            loadRoles();
            layout.show(pages, "HOME");
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(again);

        page.add(card, BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        return page;
    }

    private JPanel whiteCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 231, 241)),
                new EmptyBorder(20, 20, 20, 20)));
        return panel;
    }

    private JLabel label(String text, Color color, int size, boolean bold) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(13, 19, 13, 19));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void loadRoles() {
        roleBox.removeAllItems();
        String sql = "SELECT role_id, role_name FROM job_roles ORDER BY role_id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roleBox.addItem(new Role(rs.getInt("role_id"), rs.getString("role_name")));
            }
            if (roleBox.getItemCount() == 0) {
                JOptionPane.showMessageDialog(this,
                        "No roles found. Add roles to the job_roles table first.",
                        "No Job Roles", JOptionPane.WARNING_MESSAGE);
            }
        } catch (SQLException ex) {
            databaseError(ex);
        }
    }

    private void startAssessment() {
        activeRole = (Role) roleBox.getSelectedItem();
        if (activeRole == null) return;

        questions.clear();
        String sql = "SELECT question_id, topic, question_text, option_a, option_b, "
                + "option_c, option_d, correct_option, explanation "
                + "FROM questions WHERE role_id = ? ORDER BY question_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, activeRole.id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    questions.add(new Question(
                            rs.getInt("question_id"),
                            rs.getString("topic"),
                            rs.getString("question_text"),
                            rs.getString("option_a"),
                            rs.getString("option_b"),
                            rs.getString("option_c"),
                            rs.getString("option_d"),
                            rs.getString("correct_option"),
                            rs.getString("explanation")));
                }
            }
        } catch (SQLException ex) {
            databaseError(ex);
            return;
        }

        if (questions.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No questions found for " + activeRole.name + ".",
                    "No Questions", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        questionIndex = 0;
        score = 0;
        answered = false;
        selectedAnswer = "";
        topicStats.clear();
        displayQuestion();
        layout.show(pages, "QUIZ");
    }

    private void displayQuestion() {
        Question q = questions.get(questionIndex);
        questionCounter.setText("QUESTION " + (questionIndex + 1) + " OF " + questions.size());
        int pct = (int) (questionIndex * 100.0 / questions.size());
        progress.setValue(pct);
        progressText.setText(pct + "% completed");
        topicLabel.setText((q.topic == null ? "GENERAL" : q.topic).toUpperCase());
        questionLabel.setText("<html><div style='width:740px'>"
                + html(q.text) + "</div></html>");

        optionsPanel.removeAll();
        answerGroup = new ButtonGroup();
        selectedAnswer = "";
        answered = false;

        String[] letters = {"A", "B", "C", "D"};
        String[] values = {q.a, q.b, q.c, q.d};
        for (int i = 0; i < 4; i++) {
            final String letter = letters[i];
            JRadioButton radio = new JRadioButton("<html><div style='width:690px'>"
                    + letter + ". " + html(values[i]) + "</div></html>");
            radio.setActionCommand(letter);
            radio.setFont(new Font("SansSerif", Font.PLAIN, 15));
            radio.setForeground(INK);
            radio.setBackground(new Color(249, 250, 253));
            radio.setBorder(new EmptyBorder(11, 13, 11, 13));
            radio.setAlignmentX(Component.LEFT_ALIGNMENT);
            radio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 53));
            radio.addActionListener(e -> selectedAnswer = letter);
            answerGroup.add(radio);
            optionsPanel.add(radio);
            optionsPanel.add(Box.createVerticalStrut(8));
        }

        feedbackLabel.setText(" ");
        explanationLabel.setText(" ");
        nextButton.setText("Submit Answer  →");
        optionsPanel.revalidate();
        optionsPanel.repaint();
    }

    private void handleAnswer() {
        if (!answered) {
            if (selectedAnswer.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select an answer first.",
                        "Answer Required", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            Question q = questions.get(questionIndex);
            String topic = q.topic == null || q.topic.trim().isEmpty() ? "General" : q.topic;
            int[] stats = topicStats.computeIfAbsent(topic, k -> new int[2]);
            stats[1]++;

            if (selectedAnswer.equalsIgnoreCase(q.correct.trim())) {
                score++;
                stats[0]++;
                feedbackLabel.setForeground(GREEN);
                feedbackLabel.setText("✓ Correct answer!");
            } else {
                feedbackLabel.setForeground(RED);
                feedbackLabel.setText("✕ Incorrect. Correct answer: " + q.correct.toUpperCase());
            }

            explanationLabel.setText("<html><div style='width:740px'>Explanation: "
                    + html(q.explanation == null ? "" : q.explanation) + "</div></html>");

            for (Component c : optionsPanel.getComponents()) {
                if (c instanceof JRadioButton) c.setEnabled(false);
            }
            answered = true;
            nextButton.setText(questionIndex == questions.size() - 1
                    ? "View Results  →" : "Next Question  →");
        } else if (questionIndex < questions.size() - 1) {
            questionIndex++;
            displayQuestion();
        } else {
            showResults();
        }
    }

    private void showResults() {
        double percentage = score * 100.0 / questions.size();
        resultSummary.setText(activeRole.name + "  •  " + score + "/" + questions.size()
                + " correct  •  " + String.format(Locale.US, "%.2f%%", percentage));

        topicResults.removeAll();
        for (Map.Entry<String, int[]> entry : topicStats.entrySet()) {
            String topic = entry.getKey();
            int correct = entry.getValue()[0];
            int total = entry.getValue()[1];
            double pct = correct * 100.0 / total;

            JPanel row = new JPanel(new BorderLayout(12, 5));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(8, 0, 8, 0));

            JPanel labels = new JPanel();
            labels.setOpaque(false);
            labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
            JLabel name = label(topic + " — " + correct + "/" + total + " correct", INK, 13, true);
            JLabel advice = label(pct < 60
                    ? "Suggestion: Revise " + topic + " and practice more questions."
                    : "Suggestion: Good progress in " + topic + ".",
                    pct < 60 ? RED : GREEN, 12, false);
            labels.add(name);
            labels.add(Box.createVerticalStrut(5));
            labels.add(advice);

            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue((int) Math.round(pct));
            bar.setStringPainted(true);
            bar.setString(String.format(Locale.US, "%.0f%%", pct));
            bar.setForeground(pct < 60 ? RED : GREEN);
            bar.setBackground(new Color(230, 233, 242));
            bar.setPreferredSize(new Dimension(150, 23));

            row.add(labels, BorderLayout.CENTER);
            row.add(bar, BorderLayout.EAST);
            topicResults.add(row);
        }

        boolean saved = saveAttempt();
        saveStatus.setForeground(saved ? GREEN : RED);
        saveStatus.setText(saved
                ? "✓ Result saved successfully in MySQL."
                : "Result was not saved. Check the database error and attempts table.");

        progress.setValue(100);
        progressText.setText("100% completed");
        topicResults.revalidate();
        topicResults.repaint();
        layout.show(pages, "RESULTS");
    }

    private boolean saveAttempt() {
        String sql = "INSERT INTO attempts (student_id, role_id, score, total_questions) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            // Uses the demo student created by the supplied SQL setup.
            ps.setInt(1, 1);
            ps.setInt(2, activeRole.id);
            ps.setInt(3, score);
            ps.setInt(4, questions.size());
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            databaseError(ex);
            return false;
        }
    }

    private String html(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private void databaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Database error: " + ex.getMessage()
                        + "\nCheck DBConnection.java and your MySQL tables.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class Role {
        final int id;
        final String name;
        Role(int id, String name) {
            this.id = id;
            this.name = name;
        }
        @Override public String toString() { return name; }
    }

    private static class Question {
        final int id;
        final String topic, text, a, b, c, d, correct, explanation;
        Question(int id, String topic, String text, String a, String b, String c,
                 String d, String correct, String explanation) {
            this.id = id;
            this.topic = topic;
            this.text = text;
            this.a = a;
            this.b = b;
            this.c = c;
            this.d = d;
            this.correct = correct == null ? "" : correct.trim();
            this.explanation = explanation;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep Swing's default theme if the system theme is unavailable.
            }
            new InterviewSystemGUI().setVisible(true);
        });
    }
}
