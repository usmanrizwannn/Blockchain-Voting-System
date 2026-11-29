package voting.gui;

import voting.auth.AuthenticationService;
import voting.blockchain.Block;
import voting.election.ElectionManager;
import voting.exception.DuplicateVoteException;
import voting.exception.ElectionException;
import voting.model.Candidate;
import voting.model.Voter;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * VotingFrame: The panel where voters cast their vote.
 * Shows all candidates and allows selecting one.
 *
 * OOP Concepts Demonstrated:
 * - Composition (uses ElectionManager)
 * - Exception handling (DuplicateVoteException, ElectionException)
 * - Polymorphism (Candidate objects displayed uniformly)
 */
public class VotingFrame extends JFrame {

    private final Voter voter;
    private final AuthenticationService authService;
    private final VoterDashboard parentDashboard;
    private final ElectionManager electionManager;

    private ButtonGroup candidateGroup;
    private List<Candidate> candidates;

    public VotingFrame(Voter voter, AuthenticationService authService, VoterDashboard parent) {
        this.voter = voter;
        this.authService = authService;
        this.parentDashboard = parent;
        this.electionManager = ElectionManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("🗳 Cast Your Vote — " + voter.getName());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(600, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        // Header
        JPanel header = UITheme.headerPanel(
            "🗳 Cast Your Vote",
            "Select one candidate and click 'Submit Vote'"
        );
        add(header, BorderLayout.NORTH);

        // Candidate list
        candidates = electionManager.searchVoter(voter.getId()) != null
            ? electionManager.searchVoter(voter.getId()).isHasVoted()
                ? electionManager.getResultsSorted()   // Already voted — show sorted
                : loadCandidates()
            : loadCandidates();

        // Build scroll panel of candidate cards
        JScrollPane scrollPane = buildCandidateList();
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom buttons
        add(buildBottomPanel(), BorderLayout.SOUTH);

        // Handle window close (go back to dashboard)
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                goBack();
            }
        });

        setVisible(true);
    }

    private List<Candidate> loadCandidates() {
        List<Candidate> list = electionManager.getResultsSorted(); // sorted alphabetically here is fine
        if (list.isEmpty()) {
            UITheme.showError(this, "No candidates registered yet. Contact admin.");
        }
        return list;
    }

    private JScrollPane buildCandidateList() {
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UITheme.BG);

        candidateGroup = new ButtonGroup();

        for (Candidate c : candidates) {
            JPanel card = buildCandidateCard(c);
            listPanel.add(card);
            listPanel.add(Box.createVerticalStrut(10));
        }

        if (candidates.isEmpty()) {
            JLabel empty = UITheme.styledLabel("⚠  No candidates available. Ask admin to add candidates.",
                UITheme.FONT_BODY, UITheme.DANGER);
            empty.setHorizontalAlignment(JLabel.CENTER);
            listPanel.add(empty);
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        return scrollPane;
    }

    /**
     * Builds a card UI for a single candidate with a radio button.
     */
    private JPanel buildCandidateCard(Candidate c) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        // Radio button
        JRadioButton radio = new JRadioButton();
        radio.setBackground(Color.WHITE);
        radio.setActionCommand(c.getCandidateId());
        candidateGroup.add(radio);

        // Symbol/emoji
        JLabel symbol = new JLabel(c.getSymbol());
        symbol.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));

        // Info
        JLabel name = UITheme.styledLabel(c.getName(), UITheme.FONT_SUBTITLE, UITheme.TEXT_DARK);
        JLabel party = UITheme.styledLabel("Party: " + c.getParty(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel desc = UITheme.styledLabel(c.getDescription(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 2));
        info.setOpaque(false);
        info.add(name);
        info.add(party);
        info.add(desc);

        // ID badge
        JLabel idBadge = UITheme.styledLabel("ID: " + c.getCandidateId(), UITheme.FONT_SMALL, UITheme.PRIMARY_LIGHT);
        idBadge.setHorizontalAlignment(JLabel.RIGHT);

        card.add(radio,   BorderLayout.WEST);
        card.add(symbol,  BorderLayout.LINE_START);
        card.add(info,    BorderLayout.CENTER);
        card.add(idBadge, BorderLayout.EAST);

        // Highlight on click
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                radio.setSelected(true);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.ACCENT, 2),
                    BorderFactory.createEmptyBorder(11, 15, 11, 15)
                ));
            }
        });

        return card;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 12));
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));

        JButton submitBtn = UITheme.successButton("✅ Submit Vote");
        submitBtn.setPreferredSize(new Dimension(180, UITheme.BUTTON_HEIGHT));
        submitBtn.addActionListener(e -> handleVoteSubmission());

        JButton cancelBtn = UITheme.warningButton("← Back");
        cancelBtn.setPreferredSize(new Dimension(120, UITheme.BUTTON_HEIGHT));
        cancelBtn.addActionListener(e -> goBack());

        JLabel warn = UITheme.styledLabel("⚠ Your vote is final and cannot be changed.",
            UITheme.FONT_SMALL, UITheme.DANGER);

        panel.add(cancelBtn);
        panel.add(submitBtn);
        panel.add(warn);
        return panel;
    }

    /**
     * Handles the vote submission when voter clicks "Submit Vote".
     *
     * EXCEPTION HANDLING: DuplicateVoteException, ElectionException
     */
    private void handleVoteSubmission() {
        ButtonModel selected = candidateGroup.getSelection();

        if (selected == null) {
            UITheme.showError(this, "Please select a candidate before submitting.");
            return;
        }

        String candidateId = selected.getActionCommand();

        // Confirm before submitting
        boolean confirmed = UITheme.confirm(this,
            "Are you sure you want to vote for Candidate ID: " + candidateId + "?\n\n" +
            "⚠ This action CANNOT be undone.");

        if (!confirmed) return;

        try {
            Block block = electionManager.castVote(voter, candidateId);

            // Show success message with blockchain info
            String msg = "🎉 Your vote has been successfully cast!\n\n" +
                "Block Index : #" + block.getIndex() + "\n" +
                "Candidate   : " + candidateId + "\n" +
                "Block Hash  : " + block.getCurrentHash().substring(0, 20) + "...\n" +
                "Timestamp   : " + block.getTimestamp() + "\n\n" +
                "✅ Your vote is permanently stored on the blockchain.";

            JOptionPane.showMessageDialog(this, msg, "Vote Confirmed!", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            parentDashboard.refresh();      // Refresh the dashboard

        } catch (DuplicateVoteException ex) {
            // EXCEPTION HANDLING: Duplicate vote
            UITheme.showError(this, "🚫 " + ex.getMessage());
            goBack();

        } catch (ElectionException ex) {
            // EXCEPTION HANDLING: Election logic error
            UITheme.showError(this, "⚠ " + ex.getMessage());
        }
    }

    private void goBack() {
        dispose();
        parentDashboard.setVisible(true);
    }
}
