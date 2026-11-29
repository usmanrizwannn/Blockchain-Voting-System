package voting.gui;

import voting.auth.AuthenticationService;
import voting.exception.AuthenticationException;
import voting.model.Admin;
import voting.model.Voter;
import voting.storage.DatabaseManager;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * LoginFrame: The first screen shown to the user.
 * Handles voter login, voter registration, and admin login.
 *
 * OOP Concepts Demonstrated:
 * - Composition (has-a AuthenticationService)
 * - Event handling (ActionListener via lambdas)
 * - Exception handling (AuthenticationException)
 */
public class LoginFrame extends JFrame {

    // COMPOSITION: has-a AuthenticationService
    private final AuthenticationService authService;

    // UI components
    private JTabbedPane tabbedPane;

    // Login Tab
    private JTextField loginIdField;
    private JPasswordField loginPasswordField;

    // Register Tab
    private JTextField regIdField, regNameField, regEmailField, regCnicField;
    private JPasswordField regPasswordField;

    // Admin Tab
    private JTextField adminIdField, adminCodeField;
    private JPasswordField adminPasswordField;

    public LoginFrame() {
        this.authService = new AuthenticationService(DatabaseManager.getInstance());
        initUI();
    }

    private void initUI() {
        setTitle("🗳 Blockchain Voting System — Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UITheme.BG);

        setLayout(new BorderLayout());

        // ─── Header ───
        JPanel header = buildHeader();
        add(header, BorderLayout.NORTH);

        // ─── Tabbed Pane ───
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BODY);
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        tabbedPane.setBackground(UITheme.BG);

        tabbedPane.addTab("🔐 Voter Login",   buildLoginTab());
        tabbedPane.addTab("📝 Register",       buildRegisterTab());
        tabbedPane.addTab("🛡 Admin Login",    buildAdminTab());

        add(tabbedPane, BorderLayout.CENTER);

        // ─── Footer ───
        JLabel footer = new JLabel("Blockchain Voting System © 2026 | Secure & Transparent", JLabel.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Builds the top header panel with logo and title.
     */
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(28, 30, 24, 30));

        JLabel icon  = new JLabel("🗳", JLabel.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));

        JLabel title = new JLabel("Blockchain Voting System", JLabel.CENTER);
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Secure • Transparent • Tamper-Proof", JLabel.CENTER);
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(180, 210, 255));

        JPanel textPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        textPanel.setOpaque(false);
        textPanel.add(icon);
        textPanel.add(title);
        textPanel.add(sub);

        header.add(textPanel, BorderLayout.CENTER);
        return header;
    }

    // ─────────────── VOTER LOGIN TAB ───────────────

    private JPanel buildLoginTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        loginIdField       = UITheme.styledField("Voter ID");
        loginPasswordField = UITheme.styledPasswordField();
        JButton loginBtn   = UITheme.primaryButton("Login as Voter");
        loginBtn.setPreferredSize(new Dimension(300, UITheme.BUTTON_HEIGHT));

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(UITheme.styledLabel("Voter ID:", UITheme.FONT_BODY, UITheme.TEXT_DARK), gbc);

        gbc.gridy = 1;
        loginIdField.setPreferredSize(new Dimension(300, UITheme.FIELD_HEIGHT));
        panel.add(loginIdField, gbc);

        gbc.gridy = 2;
        panel.add(UITheme.styledLabel("Password:", UITheme.FONT_BODY, UITheme.TEXT_DARK), gbc);

        gbc.gridy = 3;
        loginPasswordField.setPreferredSize(new Dimension(300, UITheme.FIELD_HEIGHT));
        panel.add(loginPasswordField, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(16, 0, 8, 0);
        panel.add(loginBtn, gbc);

        // Hint label
        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 0, 0);
        JLabel hint = UITheme.styledLabel("Default test: ID=V001, Password=pass123", UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(JLabel.CENTER);
        panel.add(hint, gbc);

        // EXCEPTION HANDLING: wrapped in try-catch
        loginBtn.addActionListener(e -> handleVoterLogin());

        // Allow pressing Enter to login
        loginPasswordField.addActionListener(e -> handleVoterLogin());

        return panel;
    }

    private void handleVoterLogin() {
        String id  = loginIdField.getText().trim();
        String pwd = new String(loginPasswordField.getPassword());

        if (id.isEmpty() || pwd.isEmpty()) {
            UITheme.showError(this, "Please enter both Voter ID and Password.");
            return;
        }

        try {
            Voter voter = authService.loginVoter(id, pwd);
            UITheme.showSuccess(this, "Welcome, " + voter.getName() + "! 👋");
            dispose();
            new VoterDashboard(voter, authService);     // Open voter dashboard

        } catch (AuthenticationException ex) {
            UITheme.showError(this, ex.getMessage());
            loginPasswordField.setText("");
        }
    }

    // ─────────────── REGISTER TAB ───────────────

    private JPanel buildRegisterTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 40, 16, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        regIdField       = UITheme.styledField("e.g. V005");
        regNameField     = UITheme.styledField("Full Name");
        regEmailField    = UITheme.styledField("email@example.com");
        regCnicField     = UITheme.styledField("e.g. 12345-1234567-1");
        regPasswordField = UITheme.styledPasswordField();
        JButton regBtn   = UITheme.successButton("Register Now");
        regBtn.setPreferredSize(new Dimension(300, UITheme.BUTTON_HEIGHT));

        String[][] fields = {
            {"Voter ID (unique):", null},
            {"Full Name:", null},
            {"Email:", null},
            {"CNIC:", null},
            {"Password:", null}
        };
        JComponent[] inputs = {regIdField, regNameField, regEmailField, regCnicField, regPasswordField};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridy = i * 2;
            panel.add(UITheme.styledLabel(fields[i][0], UITheme.FONT_BODY, UITheme.TEXT_DARK), gbc);
            gbc.gridy = i * 2 + 1;
            inputs[i].setPreferredSize(new Dimension(300, UITheme.FIELD_HEIGHT));
            panel.add(inputs[i], gbc);
        }

        gbc.gridy = 10;
        gbc.insets = new Insets(14, 0, 0, 0);
        panel.add(regBtn, gbc);

        regBtn.addActionListener(e -> handleRegistration());
        return panel;
    }

    private void handleRegistration() {
        String id    = regIdField.getText().trim();
        String name  = regNameField.getText().trim();
        String email = regEmailField.getText().trim();
        String cnic  = regCnicField.getText().trim();
        String pwd   = new String(regPasswordField.getPassword());

        if (id.isEmpty() || name.isEmpty() || cnic.isEmpty() || pwd.isEmpty()) {
            UITheme.showError(this, "All fields are required for registration.");
            return;
        }

        try {
            Voter voter = authService.registerVoter(id, name, email, pwd, cnic);
            UITheme.showSuccess(this, "Registration successful! Welcome, " + voter.getName() +
                "\n\nYou can now login with your Voter ID.");
            clearRegisterFields();
            tabbedPane.setSelectedIndex(0);     // switch to login tab

        } catch (AuthenticationException ex) {
            UITheme.showError(this, ex.getMessage());
        }
    }

    private void clearRegisterFields() {
        regIdField.setText("");
        regNameField.setText("");
        regEmailField.setText("");
        regCnicField.setText("");
        regPasswordField.setText("");
    }

    // ─────────────── ADMIN LOGIN TAB ───────────────

    private JPanel buildAdminTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        adminIdField       = UITheme.styledField("Admin ID");
        adminPasswordField = UITheme.styledPasswordField();
        adminCodeField     = UITheme.styledField("Security Code");
        JButton adminBtn   = UITheme.dangerButton("Login as Admin");
        adminBtn.setBackground(UITheme.PRIMARY);
        adminBtn.setPreferredSize(new Dimension(300, UITheme.BUTTON_HEIGHT));

        String[] labels = {"Admin ID:", "Password:", "Security Code:"};
        JComponent[] inputs = {adminIdField, adminPasswordField, adminCodeField};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridy = i * 2;
            panel.add(UITheme.styledLabel(labels[i], UITheme.FONT_BODY, UITheme.TEXT_DARK), gbc);
            gbc.gridy = i * 2 + 1;
            inputs[i].setPreferredSize(new Dimension(300, UITheme.FIELD_HEIGHT));
            panel.add(inputs[i], gbc);
        }

        gbc.gridy = 6;
        gbc.insets = new Insets(16, 0, 8, 0);
        panel.add(adminBtn, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        JLabel hint = UITheme.styledLabel("Default: ID=ADMIN001, Pwd=admin123, Code=2026",
            UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        hint.setHorizontalAlignment(JLabel.CENTER);
        panel.add(hint, gbc);

        adminBtn.addActionListener(e -> handleAdminLogin());
        return panel;
    }

    private void handleAdminLogin() {
        String id   = adminIdField.getText().trim();
        String pwd  = new String(adminPasswordField.getPassword());
        String code = adminCodeField.getText().trim();

        if (id.isEmpty() || pwd.isEmpty() || code.isEmpty()) {
            UITheme.showError(this, "All admin fields are required.");
            return;
        }

        try {
            Admin admin = authService.loginAdmin(id, pwd, code);
            UITheme.showSuccess(this, "Admin access granted! Welcome, " + admin.getName());
            dispose();
            new AdminDashboard(admin, authService);     // Open admin dashboard

        } catch (AuthenticationException ex) {
            UITheme.showError(this, ex.getMessage());
            adminPasswordField.setText("");
        }
    }
}
