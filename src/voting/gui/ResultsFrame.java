package voting.gui;

import voting.election.ElectionManager;
import voting.model.Candidate;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

/**
 * ResultsFrame: Publicly visible election results panel.
 * Shows live vote counts with percentage bars.
 */
public class ResultsFrame extends JFrame {

    private final ElectionManager electionManager;

    public ResultsFrame() {
        this.electionManager = ElectionManager.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("📊 Election Results");
        setSize(620, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG);

        add(UITheme.headerPanel("📊 Live Election Results",
            electionManager.getElectionName() + " | Total votes: " + electionManager.getTotalVotesCast()),
            BorderLayout.NORTH);

        add(buildResultsPanel(), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        footer.setBackground(UITheme.BG);
        JButton refreshBtn = UITheme.primaryButton("↻ Refresh");
        refreshBtn.setPreferredSize(new Dimension(130, UITheme.BUTTON_HEIGHT));
        refreshBtn.addActionListener(e -> {
            dispose();
            new ResultsFrame();
        });
        JButton closeBtn = UITheme.warningButton("Close");
        closeBtn.setPreferredSize(new Dimension(100, UITheme.BUTTON_HEIGHT));
        closeBtn.addActionListener(e -> dispose());
        footer.add(refreshBtn);
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JScrollPane buildResultsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        List<Candidate> candidates = electionManager.getResultsSorted();
        int total = electionManager.getTotalVotesCast();

        // Winner banner
        Candidate winner = electionManager.getWinner();
        if (winner != null) {
            JPanel winnerBanner = new JPanel(new GridLayout(2, 1, 0, 4));
            winnerBanner.setBackground(new Color(255, 248, 220));
            winnerBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.GOLD, 2),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
            ));
            winnerBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

            JLabel winTitle = UITheme.styledLabel("🏆 CURRENT LEADER", UITheme.FONT_SUBTITLE, UITheme.GOLD);
            JLabel winName  = UITheme.styledLabel(
                winner.getSymbol() + " " + winner.getName() + " — " + winner.getParty() + " (" + winner.getVoteCount() + " votes)",
                UITheme.FONT_BODY, UITheme.TEXT_DARK
            );
            winnerBanner.add(winTitle);
            winnerBanner.add(winName);
            panel.add(winnerBanner);
            panel.add(Box.createVerticalStrut(14));
        }

        if (candidates.isEmpty()) {
            JLabel empty = UITheme.styledLabel("No candidates or votes yet.", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(empty);
        }

        // Individual candidate results
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            double pct = c.getVotePercentage(total);

            JPanel row = UITheme.cardPanel();
            row.setLayout(new BorderLayout(12, 4));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

            String medal = i == 0 ? "🥇" : i == 1 ? "🥈" : i == 2 ? "🥉" : "  ";
            JLabel rank = new JLabel(medal + " " + c.getSymbol(), JLabel.CENTER);
            rank.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
            rank.setPreferredSize(new Dimension(70, 50));

            JPanel info = new JPanel(new GridLayout(2, 1, 0, 4));
            info.setOpaque(false);
            info.add(UITheme.styledLabel(c.getName() + " — " + c.getParty(), UITheme.FONT_SUBTITLE, UITheme.TEXT_DARK));

            JProgressBar bar = new JProgressBar(0, 100);
            bar.setValue((int) pct);
            bar.setForeground(i == 0 ? UITheme.GOLD : UITheme.PRIMARY_LIGHT);
            bar.setBackground(new Color(220, 230, 240));
            bar.setPreferredSize(new Dimension(300, 18));
            info.add(bar);

            JLabel pctLabel = UITheme.styledLabel(
                String.format("%.1f%%  |  %d vote(s)", pct, c.getVoteCount()),
                UITheme.FONT_BODY, i == 0 ? UITheme.GOLD : UITheme.TEXT_DARK
            );
            pctLabel.setHorizontalAlignment(JLabel.RIGHT);

            row.add(rank,     BorderLayout.WEST);
            row.add(info,     BorderLayout.CENTER);
            row.add(pctLabel, BorderLayout.EAST);

            panel.add(row);
            panel.add(Box.createVerticalStrut(8));
        }

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }
}
