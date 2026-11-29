package voting.gui;

import voting.election.ElectionManager;
import voting.model.Candidate;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * CandidateViewerFrame: Displays all registered candidates in a clean card layout.
 * Accessible by both voters and admins.
 */
public class CandidateViewerFrame extends JFrame {

    private final ElectionManager electionManager;

    public CandidateViewerFrame(JFrame parent, boolean isModal) {
        this.electionManager = ElectionManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("👥 Registered Candidates");
        setSize(560, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(UITheme.headerPanel("👥 Candidates", "All registered candidates for this election"), BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UITheme.BG);
        listPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        List<Candidate> candidates = electionManager.getResultsSorted();

        if (candidates.isEmpty()) {
            JLabel empty = UITheme.styledLabel("No candidates registered yet. Contact the election admin.",
                UITheme.FONT_BODY, UITheme.TEXT_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            listPanel.add(Box.createVerticalStrut(40));
            listPanel.add(empty);
        }

        for (Candidate c : candidates) {
            listPanel.add(buildCandidateCard(c));
            listPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        JButton closeBtn = UITheme.primaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UITheme.BG);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel buildCandidateCard(Candidate c) {
        JPanel card = UITheme.cardPanel();
        card.setLayout(new BorderLayout(14, 0));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel symbol = new JLabel(c.getSymbol(), JLabel.CENTER);
        symbol.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        symbol.setPreferredSize(new Dimension(60, 60));

        JLabel name  = UITheme.styledLabel(c.getName(), UITheme.FONT_SUBTITLE, UITheme.TEXT_DARK);
        JLabel party = UITheme.styledLabel("Party: " + c.getParty(), UITheme.FONT_SMALL, UITheme.PRIMARY_LIGHT);
        JLabel desc  = UITheme.styledLabel(c.getDescription(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);
        JLabel id    = UITheme.styledLabel("ID: " + c.getCandidateId(), UITheme.FONT_SMALL, UITheme.TEXT_MUTED);

        JPanel info = new JPanel(new GridLayout(4, 1, 0, 2));
        info.setOpaque(false);
        info.add(name);
        info.add(party);
        info.add(desc);
        info.add(id);

        card.add(symbol, BorderLayout.WEST);
        card.add(info,   BorderLayout.CENTER);
        return card;
    }
}
