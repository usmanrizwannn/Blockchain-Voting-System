package voting.gui;

import voting.auth.AuthenticationService;
import voting.election.ElectionManager;
import voting.model.Voter;
import voting.model.Vote;
import voting.model.Candidate;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * VoterDashboard: Main screen for logged-in voters.
 * Shows voter info, voting status, and navigation options.
 *
 * OOP Concepts Demonstrated:
 * - Composition (has-a Voter, AuthenticationService, ElectionManager)
 * - Polymorphism (Voter is used as-is, treated through its interface)
 */
public class VoterDashboard extends JFrame {

    // COMPOSITION
    private final Voter voter;
    private final AuthenticationService authService;
    private final ElectionManager electionManager;

    public VoterDashboard(Voter voter, AuthenticationService authService) {
        this.voter = voter;
        this.authService = authService;
        this.electionManager = ElectionManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("🗳 Voter Dashboard — " + voter.getName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        // ─── Header ───
        add(buildHeader(), BorderLayout.NORTH);

        // ─── Content ───
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(UITheme.BG);
        content.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        content.add(buildStatusCard(), BorderLayout.NORTH);
        content.add(buildButtonGrid(), BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // ─── Footer ───
        add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel name = new JLabel("👤 " + voter.getName());
        name.setFont(UITheme.FONT_TITLE);
        name.setForeground(Color.WHITE);

        JLabel role = new JLabel("Voter ID: " + voter.getId() + " | " + electionManager.getElectionName());
        role.setFont(UITheme.FONT_SMALL);
        role.setForeground(new Color(180, 210, 255));

        JButton logoutBtn = UITheme.dangerButton("Logout");
        logoutBtn.setPreferredSize(new Dimension(100, 32));
        logoutBtn.addActionListener(e -> logout());

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setOpaque(false);
        left.add(name);
        left.add(role);

        header.add(left, BorderLayout.CENTER);
        header.add(logoutBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel buildStatusCard() {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new GridLayout(1, 3, 12, 0));

        // Voting Status
        boolean voted = voter.isHasVoted();
        JPanel statusPanel = infoBlock(
            voted ? "✅ Vote Cast" : "⬜ Not Voted Yet",
            voted ? "Your vote is recorded on the blockchain." : "You have not voted yet.",
            voted ? UITheme.ACCENT : UITheme.WARNING
        );

        // Election Status
        JPanel electionPanel = infoBlock(
            electionManager.isElectionOpen() ? "🟢 Election Open" : "🔴 Election Closed",
            "Election: " + electionManager.getElectionName(),
            electionManager.isElectionOpen() ? UITheme.ACCENT : UITheme.DANGER
        );

        // Total Votes
        int total = electionManager.getTotalVotesCast();
        JPanel totalPanel = infoBlock(
            "📊 Total Votes",
            total + " vote(s) cast so far",
            UITheme.PRIMARY_LIGHT
        );

        card.add(statusPanel);
        card.add(electionPanel);
        card.add(totalPanel);

        return card;
    }

    private JPanel infoBlock(String title, String detail, Color color) {
        JPanel p = new JPanel(new GridLayout(3, 1, 0, 4));
        p.setOpaque(false);

        JLabel bar = new JLabel("  ");
        bar.setBackground(color);
        bar.setOpaque(true);
        bar.setPreferredSize(new Dimension(4, 8));

        JLabel t = UITheme.styledLabel(title, UITheme.FONT_SUBTITLE, color);
        JLabel d = UITheme.styledLabel(detail, UITheme.FONT_SMALL, UITheme.TEXT_MUTED);

        p.add(bar);
        p.add(t);
        p.add(d);
        return p;
    }

    private JPanel buildButtonGrid() {
        JPanel grid = new JPanel(new GridLayout(2, 2, 12, 12));
        grid.setBackground(UITheme.BG);
        grid.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        // ─── Cast Vote ───
        JButton voteBtn = bigButton("🗳 Cast Your Vote",
            voter.isHasVoted() ? "Already voted!" : "Vote for your candidate",
            voter.isHasVoted() ? UITheme.TEXT_MUTED : UITheme.ACCENT);
        voteBtn.setEnabled(!voter.isHasVoted() && electionManager.isElectionOpen());
        voteBtn.addActionListener(e -> openVotingPanel());

        // ─── View Candidates ───
        JButton candidatesBtn = bigButton("👥 View Candidates",
            "See all registered candidates", UITheme.PRIMARY_LIGHT);
        candidatesBtn.addActionListener(e -> openCandidateViewer());

        // ─── View Results ───
        JButton resultsBtn = bigButton("📊 Election Results",
            "Live vote counts and results", UITheme.PRIMARY);
        resultsBtn.addActionListener(e -> openResultsPanel());

        // ─── My Vote History ───
        JButton historyBtn = bigButton("📋 My Vote Record",
            voter.isHasVoted() ? "See your blockchain vote" : "No vote cast yet",
            UITheme.WARNING);
        historyBtn.addActionListener(e -> showVoteHistory());

        grid.add(voteBtn);
        grid.add(candidatesBtn);
        grid.add(resultsBtn);
        grid.add(historyBtn);
        return grid;
    }

    /**
     * Creates a large card-style button
     */
    private JButton bigButton(String title, String detail, Color color) {
        JButton btn = new JButton("<html><center><b>" + title + "</b><br><small>" + detail + "</small></center></html>");
        btn.setFont(UITheme.FONT_BODY);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildFooter() {
        JLabel lbl = new JLabel("Logged in as: " + voter.getId() + " | CNIC: " + voter.getCnic(), JLabel.CENTER);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        lbl.setBorder(BorderFactory.createEmptyBorder(6, 0, 10, 0));
        JPanel footer = new JPanel();
        footer.setBackground(UITheme.BG);
        footer.add(lbl);
        return footer;
    }

    // ─── Navigation Methods ───

    private void openVotingPanel() {
        new VotingFrame(voter, authService, this);
        setVisible(false);
    }

    private void openCandidateViewer() {
        new CandidateViewerFrame(null, false);
    }

    private void openResultsPanel() {
        new ResultsFrame();
    }

    private void showVoteHistory() {
        if (!voter.isHasVoted()) {
            UITheme.showError(this, "You have not cast a vote yet.");
            return;
        }

        Vote voteRecord = electionManager.getVoteHistory(voter.getId());
        if (voteRecord == null) {
            UITheme.showError(this, "Vote record not found in blockchain.");
            return;
        }

        String msg = "═══════════════════════════════════\n" +
            "  YOUR BLOCKCHAIN VOTE RECORD\n" +
            "═══════════════════════════════════\n" +
            "Vote ID     : " + voteRecord.getVoteId()        + "\n" +
            "Voter ID    : " + voteRecord.getVoterId()        + "\n" +
            "Voted For   : " + voteRecord.getCandidateName()  + "\n" +
            "Candidate ID: " + voteRecord.getCandidateId()    + "\n" +
            "Timestamp   : " + voteRecord.getTimestamp()      + "\n" +
            "═══════════════════════════════════\n" +
            "✅ Your vote is secured on the blockchain.";

        JOptionPane.showMessageDialog(this, msg, "My Vote Record", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Refreshes the dashboard (called after returning from voting)
     */
    public void refresh() {
        // Reload voter data from file to get updated status
        Voter updated = ElectionManager.getInstance().searchVoter(voter.getId());
        if (updated != null && updated.isHasVoted()) {
            voter.markAsVoted(updated.getVotedForId());
        }
        dispose();
        new VoterDashboard(voter, authService);
    }

    private void logout() {
        if (UITheme.confirm(this, "Are you sure you want to logout?")) {
            authService.logout();
            dispose();
            new LoginFrame();
        }
    }
}
