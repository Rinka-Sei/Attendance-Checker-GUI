package com.mycompany.java_gui;

import java.awt.*;
import java.awt.event.*;

// ==========================================
// VIEW / CONTROLLER (GUI Framework Only)
// ==========================================
public class AttendanceCheckerGUI extends Frame implements ActionListener {
    
    // UI Components
    private Label dashboardLabel;
    private Label inputLabel;
    private Label badgeLabel;
    private TextField inputField;
    private Button checkButton;
    private TextArea displayArea;

    // UX Custom Dark Theme Colors
    private final Color COLOR_BG = new Color(24, 24, 27);        // Dark Charcoal
    private final Color COLOR_PANEL = new Color(39, 39, 42);     // Lighter Zinc for panels
    private final Color COLOR_TEXT = new Color(244, 244, 245);   // Off-White
    private final Color COLOR_ACCENT = new Color(37, 99, 235);   // Royal Blue Button
    private final Color COLOR_GREEN = new Color(34, 197, 94);    // Success Emerald
    private final Color COLOR_RED = new Color(239, 68, 68);      // Danger Crimson

    // Telemetry Session Variables
    private int totalChecked = 0;
    private int totalAtRisk = 0;

    public AttendanceCheckerGUI() {
        // Set main frame layout and base theme (4 rows stacked vertically)
        setLayout(new GridLayout(4, 1, 5, 5)); 
        setBackground(COLOR_BG);

        // --- ROW 1: LIVE COUNTER DASHBOARD PANEL (ASCII Compliant) ---
        Panel dashboardPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        dashboardPanel.setBackground(COLOR_PANEL);
        dashboardLabel = new Label("[Stats] Total Checked: 0  |  At Risk: 0");
        dashboardLabel.setForeground(COLOR_TEXT);
        dashboardLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        dashboardPanel.add(dashboardLabel);

        // --- ROW 2: INPUT CONTROLS PANEL ---
        Panel inputPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        inputPanel.setBackground(COLOR_BG);
        
        inputLabel = new Label("Absences: ");
        inputLabel.setForeground(COLOR_TEXT);
        
        inputField = new TextField("0", 6);
        inputField.setBackground(COLOR_PANEL);
        inputField.setForeground(COLOR_TEXT);
        inputField.setCaretPosition(1);
        
        checkButton = new Button("Check Status");
        checkButton.setBackground(COLOR_ACCENT);
        checkButton.setForeground(COLOR_TEXT);

        inputPanel.add(inputLabel);
        inputPanel.add(inputField);
        inputPanel.add(checkButton);

        // --- ROW 3: DYNAMIC STATUS BADGE PANEL (ASCII Compliant) ---
        Panel badgePanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        badgePanel.setBackground(COLOR_BG);
        badgeLabel = new Label("READY TO EVALUATE", Label.CENTER);
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        badgeLabel.setForeground(COLOR_TEXT);
        badgePanel.add(badgeLabel);

        // --- ROW 4: SYSTEM OUTPUT LOG MONITOR ---
        Panel logPanel = new Panel(new BorderLayout());
        displayArea = new TextArea("", 5, 38, TextArea.SCROLLBARS_VERTICAL_ONLY);
        displayArea.setBackground(COLOR_PANEL);
        displayArea.setForeground(COLOR_TEXT);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        displayArea.setEditable(false);
        logPanel.add(displayArea, BorderLayout.CENTER);

        // Assemble Panels into Frame Rows
        add(dashboardPanel);
        add(inputPanel);
        add(badgePanel);
        add(logPanel);

        // --- UX EVENT LISTENERS & SHORTCUTS ---
        checkButton.addActionListener(this);
        inputField.addActionListener(this); // Pressing 'Enter' inside text box triggers check

        // Auto-Select Text when user clicks/focuses inside input field
        inputField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                inputField.selectAll();
            }
        });

        // Frame Configuration
        setTitle("Automated Attendance Monitor");
        setSize(420, 400);
        setLocationRelativeTo(null); // Center window on screen
        setVisible(true);

        // Standard Window Closing Protocol
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent we) {
                System.exit(0);
            }
        });
    }

    /**
     * Centralized event handler execution block.
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            // 1. Extract and sanitize input string data
            String rawInput = inputField.getText().trim();
            int absencesCount = Integer.parseInt(rawInput);

            // Bounds sanity validation guard
            if (absencesCount < 0) {
                displayArea.append("(!) Input Out of Bounds: Absences cannot be a negative value.\n");
                badgeLabel.setText("[-] SYSTEM ERROR");
                badgeLabel.setForeground(COLOR_RED);
                return;
            }

            // 2. Compute logical evaluation metrics via standalone Model class
            AttendanceEvaluator evaluator = new AttendanceEvaluator(absencesCount);
            String calculatedStatus = evaluator.getStatus();

            // Increment Telemetry Session Trackers
            totalChecked++;
            if (calculatedStatus.equals("At Risk")) {
                totalAtRisk++;
                badgeLabel.setText("[!] ALERT: STUDENT AT RISK");
                badgeLabel.setForeground(COLOR_RED);
            } else {
                badgeLabel.setText("[+] STATUS: GOOD STANDING");
                badgeLabel.setForeground(COLOR_GREEN);
            }

            // Update Header Scoreboard Metrics
            dashboardLabel.setText("[Stats] Total Checked: " + totalChecked + "  |  At Risk: " + totalAtRisk);

            // 3. Document operations to system terminal window logs
            displayArea.append(">> Query #" + totalChecked + " Resulting State: " + calculatedStatus + "\n");
            
            // Highlight text field text automatically for fluid next-item data Entry
            inputField.requestFocus();
            inputField.selectAll();

        } catch (NumberFormatException ex) {
            displayArea.append("(-) Core Runtime Fault: Input must be a valid whole number.\n");
            badgeLabel.setText("[-] INVALID INPUT");
            badgeLabel.setForeground(COLOR_RED);
        }
    }

    public static void main(String[] args) {
        new AttendanceCheckerGUI();
    }
}