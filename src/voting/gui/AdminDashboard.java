package voting.gui;

import voting.auth.AuthenticationService;
import voting.election.ElectionManager;
import voting.exception.ElectionException;
import voting.model.Admin;
import voting.model.Candidate;
import voting.model.Voter;
import voting.storage.DatabaseManager;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * AdminDashboard: Complete control panel for administrators.
 * Features: add candidates, manage election, view voters, search, blockchain check.
 *
 * OOP Concepts Demonstrated:
 * - Composition (Admin, ElectionManager, DatabaseManager)
 * - Polymorphism (Admin IS-A Person)
 * - Method overriding (using getDashboardTitle() from Admin)
 * - Exception handling
 */
public class AdminDashboard extends JFrame {

    // COMPOSITION: Admin has multiple service references
    private final Admin admin;
    private final AuthenticationService authService;
    private final ElectionManager electionManager;
    private final DatabaseManager dbManager;

    // UI state
    private JLabel statusLabel;
    private JLabel electionStatusBadge;

    public AdminDashboard(Admin admin, AuthenticationService authService) {
        this.admin = admin;
        this.authService = authService;
        this.electionManager = ElectionManager.getInstance();
        this.dbManager = DatabaseManager.getInstance();
        initUI();
    }

    private void initUI() {
        // POLYMORPHISM: getDashboardTitle() is called on Admin, which overrode Person's method
        setTitle("🛡 " + admin.getDashboardTitle());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(buildHeader(), BorderLayout.NORTH);

        // Main tabbed content
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BODY);
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        tabs.addTab("📋 Overview",         buildOverviewTab());
        tabs.addTab("➕ Add Candidate",    buildAddCandidateTab());
        tabs.addTab("👥 Voter Management", buildVoterManagementTab());
        tabs.addTab("⚙ Election Control", buildElectionControlTab());
        tabs.addTab("🔗 Blockchain Viewer",buildBlockchainViewerTab());
        tabs.addTab("📊 Results",          buildResultsTab());

        add(tabs, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ─────────────── HEADER ───────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(15, 40, 80));
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("🛡 Admin Control Panel");
        title.setFont(UITheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Admin: " + admin.getName() + " [" + admin.getRole() + "] | " + electionManager.getElectionName());
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(new Color(180, 210, 255));

        electionStatusBadge = new JLabel(getElectionStatusText());
        electionStatusBadge.setFont(UITheme.FONT_BODY);
        electionStatusBadge.setForeground(electionManager.isElectionOpen() ? UITheme.ACCENT : UITheme.DANGER);

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(100, 32));
        logoutBtn.addActionListener(e -> logout());

        JPanel left = new JPanel(new GridLayout(3, 1, 0, 4));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);
        left.add(electionStatusBadge);

        header.add(left, BorderLayout.CENTER);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    private String getElectionStatusText() {
        return electionManager.isElectionOpen()
            ? "● Election is OPEN — Voting in progress"
            : "● Election is CLOSED — Voting stopped";
    }

    // ─────────────── OVERVIEW TAB ───────────────

    private JPanel buildOverviewTab() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 14, 14));
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        int totalVoters    = dbManager.getAllVoters().size();
        int totalCandidates= dbManager.getAllCandidates().size();
        int totalVotes     = electionManager.getTotalVotesCast();
        int blockCount     = electionManager.getBlockchain().size();
        boolean valid      = electionManager.validateBlockchain();
        Candidate winner   = electionManager.getWinner();

        panel.add(statCard("👥 Registered Voters", String.valueOf(totalVoters), UITheme.PRIMARY_LIGHT));
        panel.add(statCard("🏃 Candidates",         String.valueOf(totalCandidates), UITheme.WARNING));
        panel.add(statCard("🗳 Votes Cast",          String.valueOf(totalVotes), UITheme.ACCENT));
        panel.add(statCard("🔗 Blockchain Blocks",   String.valueOf(blockCount), UITheme.PRIMARY));
        panel.add(statCard("🛡 Chain Integrity",
            valid ? "✅ VALID" : "⛔ INVALID",
            valid ? UITheme.ACCENT : UITheme.DANGER));
        panel.add(statCard("🏆 Current Leader",
            winner != null ? winner.getName() : "No votes yet",
            UITheme.GOLD));

        return panel;
    }

    private JPanel statCard(String label, String value, Color color) {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridLayout(3, 1, 0, 6));

        JLabel colorBar = new JLabel("  ");
        colorBar.setBackground(color);
        colorBar.setOpaque(true);
        colorBar.setPreferredSize(new Dimension(4, 6));

        JLabel valLabel = new JLabel(value, JLabel.CENTER);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(color);

        JLabel lblLabel = new JLabel(label, JLabel.CENTER);
        lblLabel.setFont(UITheme.FONT_SMALL);
        lblLabel.setForeground(UITheme.TEXT_MUTED);

        card.add(colorBar);
        card.add(valLabel);
        card.add(lblLabel);
        return card;
    }

    // ─────────────── ADD CANDIDATE TAB ───────────────

    private JPanel buildAddCandidateTab() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UITheme.BG);
        outer.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JPanel form = UITheme.cardPanel();
        form.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);

        JTextField idField      = UITheme.styledField("e.g. C001");
        JTextField nameField    = UITheme.styledField("Candidate Full Name");
        JTextField partyField   = UITheme.styledField("Party Name");
        JTextField symbolField  = UITheme.styledField("e.g. 🦁 or any symbol");
        JTextArea  descArea     = new JTextArea(3, 30);
        descArea.setFont(UITheme.FONT_INPUT);
        descArea.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        descArea.setLineWrap(true);

        JButton addBtn = UITheme.successButton("➕ Add Candidate");
        addBtn.setPreferredSize(new Dimension(240, UITheme.BUTTON_HEIGHT));

        String[] labels = {"Candidate ID *", "Full Name *", "Party *", "Symbol", "Description"};
        JComponent[] inputs = {idField, nameField, partyField, symbolField, new JScrollPane(descArea)};

        JLabel heading = UITheme.styledLabel("Add New Candidate", UITheme.FONT_SUBTITLE, UITheme.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(heading, gbc);
        gbc.gridwidth = 1;

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i + 1;
            form.add(UITheme.styledLabel(labels[i] + ":", UITheme.FONT_BODY, UITheme.TEXT_DARK), gbc);
            gbc.gridx = 1;
            inputs[i].setPreferredSize(new Dimension(280, i == 4 ? 80 : UITheme.FIELD_HEIGHT));
            form.add(inputs[i], gbc);
        }

        gbc.gridx = 0; gbc.gridy = labels.length + 1; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 4, 4, 4);
        form.add(addBtn, gbc);

        // EXCEPTION HANDLING: in addCandidate
        addBtn.addActionListener(e -> {
            String id    = idField.getText().trim();
            String name  = nameField.getText().trim();
            String party = partyField.getText().trim();
            String sym   = symbolField.getText().trim().isEmpty() ? "★" : symbolField.getText().trim();
            String desc  = descArea.getText().trim().isEmpty() ? "No description." : descArea.getText().trim();

            if (id.isEmpty() || name.isEmpty() || party.isEmpty()) {
                UITheme.showError(this, "ID, Name, and Party are required fields.");
                return;
            }

            try {
                Candidate c = electionManager.addCandidate(id, name, party, sym, desc);
                UITheme.showSuccess(this, "Candidate '" + c.getName() + "' added successfully!");
                idField.setText(""); nameField.setText(""); partyField.setText("");
                symbolField.setText(""); descArea.setText("");
            } catch (ElectionException ex) {
                UITheme.showError(this, ex.getMessage());
            }
        });

        outer.add(form, BorderLayout.CENTER);
        return outer;
    }

    // ─────────────── VOTER MANAGEMENT TAB ───────────────

    private JPanel buildVoterManagementTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UITheme.BG);
        JTextField searchField = UITheme.styledField("Search by Voter ID...");
        searchField.setPreferredSize(new Dimension(240, UITheme.FIELD_HEIGHT));
        JButton searchBtn = UITheme.primaryButton("🔍 Search");
        searchBtn.setPreferredSize(new Dimension(120, UITheme.FIELD_HEIGHT));
        JButton refreshBtn = UITheme.warningButton("↻ Refresh");
        refreshBtn.setPreferredSize(new Dimension(110, UITheme.FIELD_HEIGHT));

        searchPanel.add(UITheme.styledLabel("Search:", UITheme.FONT_BODY, UITheme.TEXT_DARK));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(refreshBtn);

        // Table
        String[] cols = {"Voter ID", "Name", "Email", "CNIC", "Voted?"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        loadVotersIntoTable(model, null);

        JTable table = new JTable(model);
        table.setFont(UITheme.FONT_BODY);
        table.setRowHeight(28);
        table.getTableHeader().setFont(UITheme.FONT_SUBTITLE);
        table.getTableHeader().setBackground(UITheme.PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(200, 220, 255));

        JScrollPane scroll = new JScrollPane(table);

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            loadVotersIntoTable(model, query.isEmpty() ? null : query);
        });
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            loadVotersIntoTable(model, null);
        });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JLabel count = UITheme.styledLabel("Total Registered Voters: " + dbManager.getAllVoters().size(),
            UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        panel.add(count, BorderLayout.SOUTH);

        return panel;
    }

    private void loadVotersIntoTable(DefaultTableModel model, String filterById) {
        model.setRowCount(0);
        List<Voter> voters = dbManager.getAllVoters();
        for (Voter v : voters) {
            if (filterById != null && !v.getId().equalsIgnoreCase(filterById)) continue;
            model.addRow(new Object[]{
                v.getId(), v.getName(), v.getEmail(), v.getCnic(),
                v.isHasVoted() ? "✅ YES" : "❌ NO"
            });
        }
    }

    // ─────────────── ELECTION CONTROL TAB ───────────────

    private JPanel buildElectionControlTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        JLabel heading = UITheme.styledLabel("⚙ Election Controls", UITheme.FONT_TITLE, UITheme.TEXT_DARK);
        heading.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridy = 0;
        panel.add(heading, gbc);

        // Status
        JPanel statusCard = UITheme.cardPanel();
        statusCard.setLayout(new GridLayout(2, 1, 0, 4));
        JLabel statusLabel = UITheme.styledLabel(
            "Status: " + (electionManager.isElectionOpen() ? "🟢 OPEN" : "🔴 CLOSED"),
            UITheme.FONT_SUBTITLE,
            electionManager.isElectionOpen() ? UITheme.ACCENT : UITheme.DANGER
        );
        JLabel votesLabel = UITheme.styledLabel(
            "Total Votes: " + electionManager.getTotalVotesCast(),
            UITheme.FONT_BODY, UITheme.TEXT_MUTED
        );
        statusCard.add(statusLabel);
        statusCard.add(votesLabel);
        gbc.gridy = 1;
        panel.add(statusCard, gbc);

        // Open/Close election buttons
        JButton openBtn  = UITheme.successButton("🟢 Open Election");
        JButton closeBtn = UITheme.dangerButton("🔴 Close Election");
        openBtn.setPreferredSize(new Dimension(250, UITheme.BUTTON_HEIGHT));
        closeBtn.setPreferredSize(new Dimension(250, UITheme.BUTTON_HEIGHT));

        openBtn.addActionListener(e -> {
            electionManager.openElection();
            UITheme.showSuccess(this, "Election is now OPEN. Voters can cast votes.");
            statusLabel.setText("Status: 🟢 OPEN");
            statusLabel.setForeground(UITheme.ACCENT);
            electionStatusBadge.setText(getElectionStatusText());
        });

        closeBtn.addActionListener(e -> {
            if (UITheme.confirm(this, "Close the election? Voters will not be able to vote after this.")) {
                electionManager.closeElection();
                UITheme.showSuccess(this, "Election is now CLOSED.");
                statusLabel.setText("Status: 🔴 CLOSED");
                statusLabel.setForeground(UITheme.DANGER);
                electionStatusBadge.setText(getElectionStatusText());
            }
        });

        gbc.gridy = 2; panel.add(openBtn, gbc);
        gbc.gridy = 3; panel.add(closeBtn, gbc);

        // Validate blockchain
        JButton validateBtn = UITheme.primaryButton("🔍 Validate Blockchain");
        validateBtn.setPreferredSize(new Dimension(250, UITheme.BUTTON_HEIGHT));
        validateBtn.addActionListener(e -> {
            boolean valid = electionManager.validateBlockchain();
            String msg = valid
                ? "✅ Blockchain is VALID.\nAll " + electionManager.getBlockchain().size() + " blocks are intact and unmodified."
                : "⛔ Blockchain INVALID!\nOne or more blocks have been tampered with!";
            JOptionPane.showMessageDialog(this, msg, "Blockchain Validation",
                valid ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });
        gbc.gridy = 4; panel.add(validateBtn, gbc);

        // View Audit Log
        JButton auditBtn = UITheme.warningButton("📋 View Audit Log");
        auditBtn.setPreferredSize(new Dimension(250, UITheme.BUTTON_HEIGHT));
        auditBtn.addActionListener(e -> {
            JTextArea area = new JTextArea(authService.getAuditSummary());
            area.setFont(UITheme.FONT_MONO);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Audit Log", JOptionPane.PLAIN_MESSAGE);
        });
        gbc.gridy = 5; panel.add(auditBtn, gbc);

        return panel;
    }

    // ─────────────── BLOCKCHAIN VIEWER TAB ───────────────

    private JPanel buildBlockchainViewerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UITheme.BLOCKCHAIN_BG);

        JTextArea blockText = new JTextArea();
        blockText.setFont(UITheme.FONT_MONO);
        blockText.setBackground(UITheme.BLOCKCHAIN_BG);
        blockText.setForeground(UITheme.HASH_COLOR);
        blockText.setEditable(false);
        blockText.setText(buildBlockchainText());

        JScrollPane scroll = new JScrollPane(blockText);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JButton refreshBtn = UITheme.primaryButton("↻ Refresh Chain View");
        refreshBtn.addActionListener(e -> blockText.setText(buildBlockchainText()));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        topBar.setBackground(UITheme.BLOCKCHAIN_BG);
        JLabel chainLabel = UITheme.styledLabel("🔗 Blockchain Ledger — All Blocks",
            UITheme.FONT_SUBTITLE, UITheme.HASH_COLOR);
        topBar.add(chainLabel);
        topBar.add(refreshBtn);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private String buildBlockchainText() {
        StringBuilder sb = new StringBuilder();
        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("   BLOCKCHAIN VOTING LEDGER\n");
        sb.append("═══════════════════════════════════════════════════════════════════\n\n");

        List<voting.blockchain.Block> blocks = electionManager.getBlockchain().getChain();
        for (voting.blockchain.Block b : blocks) {
            sb.append(b.toDetailedString()).append("\n\n");
        }

        sb.append("═══════════════════════════════════════════════════════════════════\n");
        sb.append("TOTAL BLOCKS: ").append(blocks.size()).append(" | ");
        sb.append("VALIDITY: ").append(electionManager.validateBlockchain() ? "✔ VALID" : "✘ INVALID");
        sb.append("\n═══════════════════════════════════════════════════════════════════");
        return sb.toString();
    }

    // ─────────────── RESULTS TAB ───────────────

    private JPanel buildResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel heading = UITheme.styledLabel("📊 Election Results", UITheme.FONT_TITLE, UITheme.TEXT_DARK);
        heading.setHorizontalAlignment(JLabel.CENTER);
        panel.add(heading, BorderLayout.NORTH);

        JPanel resultsPanel = buildResultsContent();
        panel.add(new JScrollPane(resultsPanel), BorderLayout.CENTER);

        JButton refreshBtn = UITheme.primaryButton("↻ Refresh Results");
        refreshBtn.addActionListener(e -> {
            panel.remove(1);
            panel.add(new JScrollPane(buildResultsContent()), BorderLayout.CENTER);
            panel.revalidate(); panel.repaint();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UITheme.BG);
        footer.add(refreshBtn);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildResultsContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UITheme.BG);

        List<Candidate> candidates = electionManager.getResultsSorted();
        int totalVotes = electionManager.getTotalVotesCast();

        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            JPanel row = buildResultRow(c, i, totalVotes);
            content.add(row);
            content.add(Box.createVerticalStrut(8));
        }

        Candidate winner = electionManager.getWinner();
        if (winner != null) {
            JLabel winnerLabel = UITheme.styledLabel(
                "🏆 Current Winner: " + winner.getName() + " (" + winner.getParty() + ") with " + winner.getVoteCount() + " votes",
                UITheme.FONT_SUBTITLE, UITheme.GOLD);
            winnerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(Box.createVerticalStrut(12));
            content.add(winnerLabel);
        }

        if (candidates.isEmpty()) {
            JLabel empty = UITheme.styledLabel("No candidates registered yet.", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            content.add(empty);
        }

        return content;
    }

    private JPanel buildResultRow(Candidate c, int rank, int totalVotes) {
        JPanel row = UITheme.cardPanel();
        row.setLayout(new BorderLayout(12, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        String rankStr = rank == 0 ? "🥇" : rank == 1 ? "🥈" : rank == 2 ? "🥉" : "#" + (rank + 1);
        JLabel rankLabel = new JLabel(rankStr, JLabel.CENTER);
        rankLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        rankLabel.setPreferredSize(new Dimension(40, 40));

        JLabel name = UITheme.styledLabel(c.getSymbol() + " " + c.getName(), UITheme.FONT_SUBTITLE, UITheme.TEXT_DARK);
        JLabel party = UITheme.styledLabel(c.getParty(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JPanel namePanel = new JPanel(new GridLayout(2, 1));
        namePanel.setOpaque(false);
        namePanel.add(name);
        namePanel.add(party);

        double pct = c.getVotePercentage(totalVotes);
        JPanel barPanel = new JPanel(new BorderLayout(4, 2));
        barPanel.setOpaque(false);
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) pct);
        bar.setForeground(rank == 0 ? UITheme.GOLD : UITheme.PRIMARY_LIGHT);
        bar.setBackground(UITheme.BG);
        bar.setStringPainted(false);
        bar.setPreferredSize(new Dimension(200, 14));

        JLabel pctLabel = UITheme.styledLabel(
            String.format("%.1f%%  (%d votes)", pct, c.getVoteCount()),
            UITheme.FONT_BODY, rank == 0 ? UITheme.GOLD : UITheme.TEXT_DARK);
        barPanel.add(bar, BorderLayout.NORTH);
        barPanel.add(pctLabel, BorderLayout.CENTER);

        row.add(rankLabel, BorderLayout.WEST);
        row.add(namePanel, BorderLayout.CENTER);
        row.add(barPanel,  BorderLayout.EAST);
        return row;
    }

    // ─────────────── STATUS BAR ───────────────

    private JPanel buildStatusBar() {
        statusLabel = new JLabel(
            " Total Votes: " + electionManager.getTotalVotesCast() +
            " | Blocks: " + electionManager.getBlockchain().size() +
            " | Admin: " + admin.getId()
        );
        statusLabel.setFont(UITheme.FONT_SMALL);
        statusLabel.setForeground(UITheme.TEXT_MUTED);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        bar.setBackground(new Color(230, 235, 240));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        bar.add(statusLabel);
        return bar;
    }

    private void logout() {
        if (UITheme.confirm(this, "Logout from admin panel?")) {
            authService.logout();
            dispose();
            new LoginFrame();
        }
    }
}
