package voting;

import voting.election.ElectionManager;
import voting.gui.LoginFrame;
import voting.gui.UITheme;
import voting.model.Candidate;
import voting.model.Voter;
import voting.storage.DatabaseManager;

import javax.swing.*;


public class Main {

    public static void main(String[] args) {
        UITheme.applyLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║   Blockchain Voting System — Starting    ║");
            System.out.println("╚══════════════════════════════════════════╝");

            // Initialize services
            DatabaseManager db = DatabaseManager.getInstance();
            ElectionManager em = ElectionManager.getInstance();

            // Seed sample data if no candidates exist
            seedSampleDataIfEmpty(db, em);

            // Launch login screen
            new LoginFrame();

            System.out.println("Application started. GUI is ready.");
        });
    }

    private static void seedSampleDataIfEmpty(DatabaseManager db, ElectionManager em) {
        // ─── Sample Candidates ───
        if (db.getAllCandidates().isEmpty()) {
            System.out.println("Seeding sample candidates...");
            try {
                em.addCandidate("C001", "Usman Rizwan",    "Progressive Alliance",  "🦁", "Fighting for a stronger economy and job creation.");
                em.addCandidate("C002", "Usaid Mujeeb",  "Green Future Party",    "🌿", "Environmental protection and renewable energy.");
                em.addCandidate("C003", "Baria Zaidi",    "United People's Front", "⭐", "Education reform and healthcare for all citizens.");
                em.addCandidate("C004", "Rushna Rafiuddin",  "Digital Pakistan Party","💡", "Technology-driven governance and digital infrastructure.");
            } catch (Exception e) {
                System.out.println("Candidates already exist or error: " + e.getMessage());
            }
        }

        if (db.getAllVoters().isEmpty()) {
            System.out.println("Seeding sample voters...");
            try {
                Voter v1 = new Voter("V001", "Bilal Khan",   "bilal@email.com",   "pass123", "12345-1111111-1");
                Voter v2 = new Voter("V002", "Saad Salman",   "saad@email.com",  "pass123", "12345-2222222-2");
                Voter v3 = new Voter("V003", "Mazim Nizami",  "mazim@email.com", "pass123", "12345-3333333-3");
                Voter v4 = new Voter("V004", "Ahmad Hussain",  "ahmad@email.com",  "pass123", "12345-4444444-4");
                Voter v5 = new Voter("V005", "M. Zain ", "zain@email.com","pass123", "12345-5555555-5");

                db.saveVoter(v1);
                db.saveVoter(v2);
                db.saveVoter(v3);
                db.saveVoter(v4);
                db.saveVoter(v5);
                System.out.println("5 sample voters seeded. Login with ID: V001, Password: pass123");
            } catch (Exception e) {
                System.out.println("Voters already exist: " + e.getMessage());
            }
        }

        System.out.println("Data ready: "
            + db.getAllVoters().size() + " voters, "
            + db.getAllCandidates().size() + " candidates.");
    }
}
