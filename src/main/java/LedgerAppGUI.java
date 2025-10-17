import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class LedgerAppGUI extends JFrame {
    private final Ledger ledger = new Ledger();
    private final Report report = new Report();
    private final JTextArea outputArea;

    public LedgerAppGUI() {
        setTitle("💰 Accounting Ledger Application");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create layout
        setLayout(new BorderLayout());

        // Header label
        JLabel header = new JLabel("📘 Accounting Ledger System", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setOpaque(true);
        header.setBackground(new Color(54, 84, 134));
        header.setForeground(Color.WHITE);
        add(header, BorderLayout.NORTH);

        // Output area
        outputArea = new JTextArea();
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        outputArea.setEditable(false);
        outputArea.setMargin(new Insets(10, 10, 10, 10));
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Sidebar panel
        JPanel sidePanel = new JPanel(new GridLayout(0, 1, 10, 10));
        sidePanel.setBackground(new Color(240, 240, 240));
        sidePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnAddDeposit = new JButton("➕ Add Deposit");
        JButton btnMakePayment = new JButton("💳 Make Payment");
        JButton btnViewAll = new JButton("📄 View All Transactions");
        JButton btnReports = new JButton("📊 Open Reports");
        JButton btnExit = new JButton("❌ Exit");

        sidePanel.add(btnAddDeposit);
        sidePanel.add(btnMakePayment);
        sidePanel.add(btnViewAll);
        sidePanel.add(btnReports);
        sidePanel.add(btnExit);

        add(sidePanel, BorderLayout.WEST);

        // Button actions
        btnAddDeposit.addActionListener(e -> addDeposit());
        btnMakePayment.addActionListener(e -> makePayment());
        btnViewAll.addActionListener(e -> displayAll());
        btnReports.addActionListener(e -> openReportMenu());
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void addDeposit() {
        String description = JOptionPane.showInputDialog(this, "Enter description:");
        String vendor = JOptionPane.showInputDialog(this, "Enter vendor:");
        double amount = Double.parseDouble(JOptionPane.showInputDialog(this, "Enter amount:"));
        ledger.addDeposit(description, vendor, amount);
        outputArea.setText("✅ Deposit added successfully!\n");
    }

    private void makePayment() {
        String description = JOptionPane.showInputDialog(this, "Enter payment description:");
        String vendor = JOptionPane.showInputDialog(this, "Enter vendor:");
        double amount = Double.parseDouble(JOptionPane.showInputDialog(this, "Enter amount:"));
        ledger.makePayment(description, vendor, amount);
        outputArea.setText("✅ Payment recorded successfully!\n");
    }

    private void displayAll() {
        StringBuilder sb = new StringBuilder();
        sb.append("-------------------------------------------------------------\n");
        sb.append("Date        | Time     | Description        | Vendor   | Amount\n");
        sb.append("-------------------------------------------------------------\n");

        for (Transaction t : ledger.getTransactions()) {
            sb.append(String.format("%-12s | %-8s | %-20s | %-10s | %10.2f%n",
                    t.getDate(), t.getTime(), t.getDescription(), t.getVendor(), t.getAmount()));
        }

        outputArea.setText(sb.toString());
    }

    private void openReportMenu() {
        String[] options = {
                "📅 Month-to-Date",
                "📆 Previous Month",
                "📈 Year-to-Date",
                "📊 Previous Year",
                "🏷️ Search by Vendor",
                "🔍 Custom Search",
                "❌ Cancel"
        };

        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Select Report Type:",
                "Reports Menu",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == null || choice.equals("❌ Cancel")) return;

        switch (choice) {
            case "📅 Month-to-Date" -> runReport(() -> report.monthToDate(ledger.getTransactions()));
            case "📆 Previous Month" -> runReport(() -> report.previousMonth(ledger.getTransactions()));
            case "📈 Year-to-Date" -> runReport(() -> report.yearToDate(ledger.getTransactions()));
            case "📊 Previous Year" -> runReport(() -> report.previousYear(ledger.getTransactions()));
            case "🏷️ Search by Vendor" -> {
                String vendor = JOptionPane.showInputDialog(this, "Enter vendor name:");
                runReport(() -> report.searchByVendor(ledger.getTransactions(), vendor));
            }
            case "🔍 Custom Search" -> openCustomSearch();
        }
    }

    private void openCustomSearch() {
        JTextField startDateField = new JTextField();
        JTextField endDateField = new JTextField();
        JTextField vendorField = new JTextField();
        JTextField descField = new JTextField();
        JTextField minAmtField = new JTextField();
        JTextField maxAmtField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Start Date (YYYY-MM-DD):")); panel.add(startDateField);
        panel.add(new JLabel("End Date (YYYY-MM-DD):")); panel.add(endDateField);
        panel.add(new JLabel("Vendor:")); panel.add(vendorField);
        panel.add(new JLabel("Description:")); panel.add(descField);
        panel.add(new JLabel("Min Amount:")); panel.add(minAmtField);
        panel.add(new JLabel("Max Amount:")); panel.add(maxAmtField);

        int result = JOptionPane.showConfirmDialog(this, panel, "🔍 Custom Search",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            LocalDate start = startDateField.getText().isEmpty() ? null : LocalDate.parse(startDateField.getText());
            LocalDate end = endDateField.getText().isEmpty() ? null : LocalDate.parse(endDateField.getText());
            String vendor = vendorField.getText().isEmpty() ? null : vendorField.getText();
            String desc = descField.getText().isEmpty() ? null : descField.getText();
            Double min = minAmtField.getText().isEmpty() ? null : Double.parseDouble(minAmtField.getText());
            Double max = maxAmtField.getText().isEmpty() ? null : Double.parseDouble(maxAmtField.getText());

            runReport(() -> report.customSearch(ledger.getTransactions(), start, end, vendor, desc, min, max));
        }
    }

    // Redirect report output from console to JTextArea
    private void runReport(Runnable reportAction) {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream ps = new java.io.PrintStream(baos);
        java.io.PrintStream oldOut = System.out;
        System.setOut(ps);

        reportAction.run();

        System.out.flush();
        System.setOut(oldOut);

        outputArea.setText(baos.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LedgerAppGUI().setVisible(true));
    }
}
