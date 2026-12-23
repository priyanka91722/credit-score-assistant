package com.creditassistant;

import com.creditassistant.cli.ConsoleInputReader;
import com.creditassistant.cli.ReportFormatter;
import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.CreditReport;
import com.creditassistant.model.LoanType;
import com.creditassistant.service.CreditReportService;
import com.creditassistant.validation.InputValidator;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Interactive CLI entry point for the Credit Score Improvement Assistant.
 */
public class Main {

    private final ConsoleInputReader input;
    private final CreditReportService reportService;
    private final ReportFormatter formatter;

    public Main(ConsoleInputReader input, CreditReportService reportService, ReportFormatter formatter) {
        this.input = input;
        this.reportService = reportService;
        this.formatter = formatter;
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Main app = new Main(
                    new ConsoleInputReader(scanner),
                    new CreditReportService(),
                    new ReportFormatter()
            );
            app.run();
        } catch (NoSuchElementException ex) {
            System.out.println("\nInput closed. Exiting Credit Score Improvement Assistant.");
        }
    }

    public void run() {
        printBanner();
        boolean running = true;

        while (running) {
            System.out.println("MAIN MENU");
            System.out.println("  1. Assess my credit profile");
            System.out.println("  2. View a sample report (demo profile)");
            System.out.println("  3. About & limitations");
            System.out.println("  4. Exit");

            int choice = input.readMenuChoice("Select an option (1-4): ", 1, 4);
            switch (choice) {
                case 1 -> handleAssessment();
                case 2 -> handleDemoReport();
                case 3 -> printAbout();
                case 4 -> {
                    running = false;
                    System.out.println("\nThank you for using Credit Score Improvement Assistant. Borrow responsibly!");
                }
                default -> throw new IllegalStateException("Unexpected menu choice: " + choice);
            }
        }
    }

    private void handleAssessment() {
        System.out.println("\n--- Enter Your Credit Details ---");

        double cardLimit = input.readDouble(
                "Total credit card limit in Rs. (enter 0 if no card): ",
                InputValidator::validateCreditCardLimit
        );

        double cardUsed = 0.0;
        if (cardLimit > 0) {
            cardUsed = input.readDouble(
                    "Current credit card amount used / statement balance in Rs.: ",
                    value -> InputValidator.validateCreditCardUsed(value, cardLimit)
            );
        }

        int missedPayments = input.readInt(
                "Missed or late payments in the last 12 months: ",
                InputValidator::validateMissedPayments
        );

        double oldestAccountAge = input.readDouble(
                "Age of your oldest credit account in years (e.g., 2.5, or 0 if none): ",
                InputValidator::validateOldestAccountAge
        );

        LoanType loanType = LoanType.NONE;
        boolean hasLoan = input.readYesNo("Do you currently have any running loan? (y/n): ");
        if (hasLoan) {
            System.out.println("  Select running loan type:");
            System.out.println("    1. Secured (Home, Auto, Gold loan)");
            System.out.println("    2. Unsecured (Personal, Consumer, Education loan)");
            System.out.println("    3. Both secured and unsecured loans");
            int loanChoice = input.readMenuChoice("  Enter loan type (1-3): ", 1, 3);
            loanType = InputValidator.parseLoanTypeChoice(loanChoice);
        }

        int recentApps = input.readInt(
                "New loan or credit card applications in the last 6 months: ",
                InputValidator::validateRecentApplications
        );

        CreditProfile profile = new CreditProfile(
                cardLimit,
                cardUsed,
                missedPayments,
                oldestAccountAge,
                loanType,
                recentApps
        );

        CreditReport report = reportService.generateReport(profile);
        System.out.println(formatter.format(report));
    }

    private void handleDemoReport() {
        CreditProfile demoProfile = new CreditProfile(
                100_000.0,
                72_000.0,
                2,
                1.5,
                LoanType.UNSECURED,
                4
        );
        System.out.println("\nShowing sample report for a salaried borrower rebuilding credit...");
        CreditReport report = reportService.generateReport(demoProfile);
        System.out.println(formatter.format(report));
    }

    private void printAbout() {
        System.out.println("""

                --- About & Limitations ---
                Credit Score Improvement Assistant helps first-time borrowers, salaried
                individuals, and people rebuilding credit understand which habits may be
                hurting their credit health and what to address first.

                Factors evaluated:
                  1. Payment History      - missed/late payments in the last 12 months
                  2. Card Utilisation     - credit card balance relative to limit
                  3. Credit Age           - age of the oldest credit account
                  4. Credit Mix           - balance of cards and running loans
                  5. Recent Applications  - new applications in the last 6 months

                Limitations:
                  - Uses user-entered data and rule-based logic only.
                  - Does NOT fetch credit bureau reports.
                  - Does NOT calculate an actual CIBIL score.
                  - Does NOT guarantee score improvement.

                Planned optional module (future extension):
                  - "Can I Afford This Loan?" affordability check using monthly income,
                    existing EMIs, and proposed EMI.
                """);
    }

    private void printBanner() {
        System.out.println("============================================================================");
        System.out.println("                  CREDIT SCORE IMPROVEMENT ASSISTANT                        ");
        System.out.println("        Understand your credit habits. Fix what matters first.              ");
        System.out.println("============================================================================");
        System.out.println();
    }
}
