import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

public class ContractVisionApp extends JFrame {

    private JTextArea textArea;
    private JTextArea clauseArea;
    private JTextArea riskArea;
    private JTextArea boundaryArea;

    public ContractVisionApp() {
        setTitle("Contract Vision - AI Legal Clause Insights");
        setSize(900, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

      
        JPanel topPanel = new JPanel();
        JButton uploadBtn = new JButton("Upload Contract");
        JButton extractBtn = new JButton("Extract Clauses");
        JButton riskBtn = new JButton("Detect Risks");
        JButton boundaryBtn = new JButton("Enforce Boundaries");
        topPanel.add(uploadBtn);
        topPanel.add(extractBtn);
        topPanel.add(riskBtn);
        topPanel.add(boundaryBtn);

        textArea = new JTextArea("Uploaded Document Content...");
        clauseArea = new JTextArea("Extracted Clauses...");
        riskArea = new JTextArea("Risky Clauses...");
        boundaryArea = new JTextArea("Boundary Violations...");

        textArea.setLineWrap(true);
        clauseArea.setLineWrap(true);
        riskArea.setLineWrap(true);
        boundaryArea.setLineWrap(true);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Document", new JScrollPane(textArea));
        tabbedPane.addTab("Clauses", new JScrollPane(clauseArea));
        tabbedPane.addTab("Risks", new JScrollPane(riskArea));
        tabbedPane.addTab("Boundaries", new JScrollPane(boundaryArea));

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        uploadBtn.addActionListener(e -> uploadDocument());
        extractBtn.addActionListener(e -> extractClauses());
        riskBtn.addActionListener(e -> detectRisks());
        boundaryBtn.addActionListener(e -> enforceBoundaries());
    }

    private void uploadDocument() {
        JFileChooser fileChooser = new JFileChooser();
        int option = fileChooser.showOpenDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                textArea.setText("");
                String line;
                while ((line = br.readLine()) != null) {
                    textArea.append(line + "\n");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
            }
        }
    }

    private void extractClauses() {
        String docText = textArea.getText();
        if (docText.trim().isEmpty()) {
            clauseArea.setText("No document uploaded.");
            return;
        }
        
        String[] clauses = docText.split("(?i)clause|(?i)section");
        clauseArea.setText("");
        for (String clause : clauses) {
            clause = clause.trim();
            if (!clause.isEmpty()) {
                clauseArea.append("Clause: " + clause + "\n\n");
            }
        }
    }

    private void detectRisks() {
        String clauses = clauseArea.getText();
        riskArea.setText("");
        if (clauses.trim().isEmpty()) {
            riskArea.setText("No clauses extracted.");
            return;
        }
        String[] riskyKeywords = {"penalty", "termination", "liability", "indemnity", "confidentiality", "breach"};

        for (String line : clauses.split("\n")) {
            boolean risky = false;
            for (String word : riskyKeywords) {
                if (line.toLowerCase().contains(word)) {
                    risky = true;
                    break;
                }
            }
            if (risky) {
                riskArea.append("[HIGH RISK] " + line + "\n");
            }
        }
    }

    private void enforceBoundaries() {
        String clauses = clauseArea.getText();
        boundaryArea.setText("");
        if (clauses.trim().isEmpty()) {
            boundaryArea.setText("No clauses extracted.");
            return;
        }

        // Simple thresholds (customize as needed)
        int liabilityLimit = 1_000_000; // $1,000,000
        int noticeLimit = 90; // days
        int confidentialityLimit = 10; // years

        for (String line : clauses.split("\n")) {
            String lower = line.toLowerCase();

            if (lower.contains("liability") && line.matches(".*\\d+.*")) {
                int num = extractFirstNumber(line);
                if (num > liabilityLimit) {
                    boundaryArea.append("[LIABILITY EXCEEDS $ " + liabilityLimit + "] " + line + "\n");
                }
            }

            if (lower.contains("notice") && line.matches(".*\\d+.*")) {
                int num = extractFirstNumber(line);
                if (num > noticeLimit) {
                    boundaryArea.append("[NOTICE PERIOD > " + noticeLimit + " days] " + line + "\n");
                }
            }

            if (lower.contains("confidentiality") && line.matches(".*\\d+.*")) {
                int num = extractFirstNumber(line);
                if (num > confidentialityLimit) {
                    boundaryArea.append("[CONFIDENTIALITY TERM > " + confidentialityLimit + " years] " + line + "\n");
                }
            }
        }
    }
   

    private int extractFirstNumber(String text) {
        String digitsOnly = text.replaceAll("[^0-9]+", " ").trim();
        if (digitsOnly.isEmpty()) return 0;
        try {
            String first = digitsOnly.split("\\s+")[0];
            return Integer.parseInt(first);
        } catch (Exception e) {
            return 0;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ContractVisionApp().setVisible(true);
        });
    }
}
