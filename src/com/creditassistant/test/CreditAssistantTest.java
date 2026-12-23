package com.creditassistant.test;

import com.creditassistant.cli.ReportFormatter;
import com.creditassistant.model.AffordabilityRating;
import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.CreditReport;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.model.FactorName;
import com.creditassistant.model.LoanAffordabilityInput;
import com.creditassistant.model.LoanAffordabilityResult;
import com.creditassistant.model.LoanType;
import com.creditassistant.model.Rating;
import com.creditassistant.service.CardUtilisationEvaluator;
import com.creditassistant.service.CreditAgeEvaluator;
import com.creditassistant.service.CreditMixEvaluator;
import com.creditassistant.service.CreditReportService;
import com.creditassistant.service.LoanAffordabilityService;
import com.creditassistant.service.PaymentHistoryEvaluator;
import com.creditassistant.service.RecentApplicationsEvaluator;
import com.creditassistant.validation.InputValidator;

import java.util.List;
import java.util.Objects;

/**
 * Zero-dependency unit test runner for the Credit Score Improvement Assistant.
 * Run with: java -cp out com.creditassistant.test.CreditAssistantTest
 */
public class CreditAssistantTest {

    private int passed = 0;
    private int failed = 0;

    public static void main(String[] args) {
        CreditAssistantTest suite = new CreditAssistantTest();
        suite.runAll();
    }

    private void runAll() {
        test("InputValidator accepts valid profiles", this::testValidProfiles);
        test("InputValidator rejects invalid inputs", this::testInvalidInputs);
        test("InputValidator parses yes/no and loan choices", this::testHelperParsers);
        test("PaymentHistoryEvaluator ratings and thin file", this::testPaymentHistory);
        test("CardUtilisationEvaluator bands and over-limit", this::testCardUtilisation);
        test("CreditAgeEvaluator bands", this::testCreditAge);
        test("CreditMixEvaluator combinations", this::testCreditMix);
        test("RecentApplicationsEvaluator bands", this::testRecentApplications);
        test("CreditReportService ranks highest impact issues first and caps at 3", this::testRankingAndCap);
        test("CreditReportService tie-breaks by factor weight", this::testTieBreakingByWeight);
        test("CreditReportService returns no urgent actions for strong profile", this::testStrongProfileNoActions);
        test("CreditReportService throws on invalid profile", this::testServiceRejectsInvalidProfile);
        test("ReportFormatter renders readable report with disclaimer", this::testReportFormatterOutput);
        test("InputValidator validates loan affordability inputs", this::testAffordabilityValidation);
        test("LoanAffordabilityService classifies Safe, Risky, and Avoid boundaries", this::testAffordabilityRatings);
        test("LoanAffordabilityService rejects invalid input", this::testAffordabilityRejectsInvalid);
        test("ReportFormatter renders affordability verdict with disclaimer", this::testAffordabilityFormatterOutput);

        System.out.println("\n----------------------------------------");
        System.out.println("Test summary: " + passed + " passed, " + failed + " failed.");
        System.out.println("----------------------------------------");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private void testValidProfiles() {
        CreditProfile firstTime = new CreditProfile(0, 0, 0, 0, LoanType.NONE, 0);
        CreditProfile overLimit = new CreditProfile(50_000, 62_000, 3, 2.5, LoanType.SECURED, 5);
        assertTrue(InputValidator.validateProfile(firstTime).isEmpty(), "First-time borrower should be valid");
        assertTrue(InputValidator.validateProfile(overLimit).isEmpty(), "Over-limit card balance should be valid input");
    }

    private void testInvalidInputs() {
        assertNotNull(InputValidator.validateCreditCardLimit(-1), "Negative limit should fail");
        assertNotNull(InputValidator.validateCreditCardLimit(Double.NaN), "NaN limit should fail");
        assertNotNull(InputValidator.validateCreditCardLimit(200_000_000), "Excessive limit should fail");
        assertNotNull(InputValidator.validateCreditCardUsed(-10, 50_000), "Negative used should fail");
        assertNotNull(InputValidator.validateCreditCardUsed(1000, 0), "Non-zero used with zero limit should fail");
        assertNotNull(InputValidator.validateMissedPayments(-1), "Negative missed payments should fail");
        assertNotNull(InputValidator.validateMissedPayments(121), "Excessive missed payments should fail");
        assertNotNull(InputValidator.validateOldestAccountAge(-0.5), "Negative age should fail");
        assertNotNull(InputValidator.validateOldestAccountAge(81), "Age over 80 should fail");
        assertNotNull(InputValidator.validateRecentApplications(-2), "Negative apps should fail");
        assertNotNull(InputValidator.validateRecentApplications(51), "Excessive apps should fail");
        assertTrue(!InputValidator.validateProfile(null).isEmpty(), "Null profile should fail");
    }

    private void testHelperParsers() {
        assertEquals(Boolean.TRUE, InputValidator.parseYesNo("Y"), "Y parses true");
        assertEquals(Boolean.TRUE, InputValidator.parseYesNo(" yes "), "yes parses true");
        assertEquals(Boolean.FALSE, InputValidator.parseYesNo("n"), "n parses false");
        assertEquals(Boolean.FALSE, InputValidator.parseYesNo("No"), "No parses false");
        assertNull(InputValidator.parseYesNo("maybe"), "maybe returns null");
        assertEquals(LoanType.SECURED, InputValidator.parseLoanTypeChoice(1), "1 -> SECURED");
        assertEquals(LoanType.UNSECURED, InputValidator.parseLoanTypeChoice(2), "2 -> UNSECURED");
        assertEquals(LoanType.BOTH, InputValidator.parseLoanTypeChoice(3), "3 -> BOTH");
        assertNull(InputValidator.parseLoanTypeChoice(4), "4 -> null");
    }

    private void testPaymentHistory() {
        PaymentHistoryEvaluator eval = new PaymentHistoryEvaluator();
        assertEquals(Rating.FAIR, eval.evaluate(profile(0, 0, 0, 0, LoanType.NONE, 0)).rating(), "Thin file -> FAIR");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 0)).rating(), "0 missed -> EXCELLENT");
        assertEquals(Rating.FAIR, eval.evaluate(profile(50_000, 5_000, 1, 2, LoanType.NONE, 0)).rating(), "1 missed -> FAIR");
        assertEquals(Rating.POOR, eval.evaluate(profile(50_000, 5_000, 2, 2, LoanType.NONE, 0)).rating(), "2 missed -> POOR");
        assertEquals(Rating.CRITICAL, eval.evaluate(profile(50_000, 5_000, 3, 2, LoanType.NONE, 0)).rating(), "3 missed -> CRITICAL");
    }

    private void testCardUtilisation() {
        CardUtilisationEvaluator eval = new CardUtilisationEvaluator();
        assertEquals(Rating.FAIR, eval.evaluate(profile(0, 0, 0, 2, LoanType.SECURED, 0)).rating(), "No card -> FAIR");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(100_000, 0, 0, 2, LoanType.NONE, 0)).rating(), "0% -> EXCELLENT");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(100_000, 10_000, 0, 2, LoanType.NONE, 0)).rating(), "10% -> EXCELLENT");
        assertEquals(Rating.GOOD, eval.evaluate(profile(100_000, 30_000, 0, 2, LoanType.NONE, 0)).rating(), "30% -> GOOD");
        assertEquals(Rating.FAIR, eval.evaluate(profile(100_000, 45_000, 0, 2, LoanType.NONE, 0)).rating(), "45% -> FAIR");
        assertEquals(Rating.POOR, eval.evaluate(profile(100_000, 72_000, 0, 2, LoanType.NONE, 0)).rating(), "72% -> POOR");
        FactorAssessment over = eval.evaluate(profile(100_000, 115_000, 0, 2, LoanType.NONE, 0));
        assertEquals(Rating.CRITICAL, over.rating(), "115% -> CRITICAL");
        assertTrue(over.reason().contains("15,000"), "Over-limit reason should show excess amount");
    }

    private void testCreditAge() {
        CreditAgeEvaluator eval = new CreditAgeEvaluator();
        assertEquals(Rating.POOR, eval.evaluate(profile(50_000, 5_000, 0, 0, LoanType.NONE, 0)).rating(), "0 yrs -> POOR");
        assertEquals(Rating.POOR, eval.evaluate(profile(50_000, 5_000, 0, 0.8, LoanType.NONE, 0)).rating(), "0.8 yrs -> POOR");
        assertEquals(Rating.FAIR, eval.evaluate(profile(50_000, 5_000, 0, 1.0, LoanType.NONE, 0)).rating(), "1 yr -> FAIR");
        assertEquals(Rating.GOOD, eval.evaluate(profile(50_000, 5_000, 0, 3.0, LoanType.NONE, 0)).rating(), "3 yrs -> GOOD");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(50_000, 5_000, 0, 5.0, LoanType.NONE, 0)).rating(), "5 yrs -> EXCELLENT");
    }

    private void testCreditMix() {
        CreditMixEvaluator eval = new CreditMixEvaluator();
        assertEquals(Rating.POOR, eval.evaluate(profile(0, 0, 0, 0, LoanType.NONE, 0)).rating(), "None -> POOR");
        assertEquals(Rating.FAIR, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 0)).rating(), "Card only -> FAIR");
        assertEquals(Rating.FAIR, eval.evaluate(profile(0, 0, 0, 2, LoanType.SECURED, 0)).rating(), "Secured loan only -> FAIR");
        assertEquals(Rating.POOR, eval.evaluate(profile(0, 0, 0, 2, LoanType.UNSECURED, 0)).rating(), "Unsecured loan only -> POOR");
        assertEquals(Rating.GOOD, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.UNSECURED, 0)).rating(), "Card + Unsecured -> GOOD");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.SECURED, 0)).rating(), "Card + Secured -> EXCELLENT");
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.BOTH, 0)).rating(), "Card + Both -> EXCELLENT");
    }

    private void testRecentApplications() {
        RecentApplicationsEvaluator eval = new RecentApplicationsEvaluator();
        assertEquals(Rating.EXCELLENT, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 0)).rating(), "0 apps -> EXCELLENT");
        assertEquals(Rating.GOOD, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 1)).rating(), "1 app -> GOOD");
        assertEquals(Rating.FAIR, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 2)).rating(), "2 apps -> FAIR");
        assertEquals(Rating.POOR, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 3)).rating(), "3 apps -> POOR");
        assertEquals(Rating.POOR, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 4)).rating(), "4 apps -> POOR");
        assertEquals(Rating.CRITICAL, eval.evaluate(profile(50_000, 5_000, 0, 2, LoanType.NONE, 5)).rating(), "5 apps -> CRITICAL");
    }

    private void testRankingAndCap() {
        CreditReportService service = new CreditReportService();
        // Payment history POOR (3*35=105), Utilisation POOR (3*30=90),
        // Credit age FAIR (2*15=30), Recent apps CRITICAL (4*10=40)
        CreditProfile profile = profile(100_000, 72_000, 2, 1.5, LoanType.NONE, 5);
        CreditReport report = service.generateReport(profile);

        assertEquals(5, report.assessments().size(), "Should evaluate all 5 factors");
        List<FactorAssessment> top = report.topActions();
        assertEquals(3, top.size(), "Top actions should be capped at 3");
        assertEquals(FactorName.PAYMENT_HISTORY, top.get(0).factor(), "1st should be Payment History (105)");
        assertEquals(FactorName.CARD_UTILISATION, top.get(1).factor(), "2nd should be Card Utilisation (90)");
        assertEquals(FactorName.RECENT_APPLICATIONS, top.get(2).factor(), "3rd should be Recent Applications (40)");
        assertEquals("Needs Immediate Attention", report.overallStanding(), "Critical rating triggers immediate attention");
    }

    private void testTieBreakingByWeight() {
        CreditReportService service = new CreditReportService();
        // Credit Age POOR (3*15=45), Credit Mix POOR (3*10=30), Recent Apps POOR (3*10=30)
        CreditProfile profile = profile(0, 0, 0, 0.5, LoanType.UNSECURED, 3);
        CreditReport report = service.generateReport(profile);

        List<FactorAssessment> top = report.topActions();
        assertEquals(3, top.size(), "Should return 3 top actions");
        // Payment history is EXCELLENT (0 missed, has history), Card Utilisation is FAIR (2*30=60)
        assertEquals(FactorName.CARD_UTILISATION, top.get(0).factor(), "Card Utilisation (60) should be first");
        assertEquals(FactorName.CREDIT_AGE, top.get(1).factor(), "Credit Age (45) should be second");
        assertEquals(FactorName.CREDIT_MIX, top.get(2).factor(), "Credit Mix (30) precedes Recent Apps (30) on ordinal tie-break");

        // Exact priorityScore tie between Credit Age FAIR (2*15=30) and Recent Apps POOR (3*10=30)
        CreditReport tieReport = service.generateReport(profile(100_000, 72_000, 2, 1.5, LoanType.UNSECURED, 4));
        assertEquals(FactorName.RECENT_APPLICATIONS, tieReport.topActions().get(2).factor(),
                "POOR Recent Applications (30) should beat FAIR Credit Age (30) by higher severity");
    }

    private void testStrongProfileNoActions() {
        CreditReportService service = new CreditReportService();
        CreditProfile strong = profile(200_000, 15_000, 0, 7.0, LoanType.SECURED, 0);
        CreditReport report = service.generateReport(strong);

        assertTrue(report.topActions().isEmpty(), "Strong profile should have zero urgent actions");
        assertEquals("Strong Credit Habits", report.overallStanding(), "Overall standing should be Strong Credit Habits");

        CreditReport thinFile = service.generateReport(profile(0, 0, 0, 0, LoanType.NONE, 0));
        assertEquals("Thin Credit File (Ready to Build)", thinFile.overallStanding(),
                "First-time borrower should receive thin-file label");
    }

    private void testServiceRejectsInvalidProfile() {
        CreditReportService service = new CreditReportService();
        CreditProfile invalid = new CreditProfile(0, 5000, 0, 1, LoanType.NONE, 0);
        boolean threw = false;
        try {
            service.generateReport(invalid);
        } catch (IllegalArgumentException ex) {
            threw = true;
        }
        assertTrue(threw, "Invalid profile should throw IllegalArgumentException");
    }

    private void testReportFormatterOutput() {
        CreditReportService service = new CreditReportService();
        CreditReport report = service.generateReport(profile(100_000, 72_000, 2, 1.5, LoanType.UNSECURED, 4));
        String output = new ReportFormatter().format(report);

        assertTrue(output.contains("CREDIT SCORE IMPROVEMENT REPORT"), "Header missing");
        assertTrue(output.contains("Payment History"), "Payment History missing");
        assertTrue(output.contains("Card Utilisation"), "Card Utilisation missing");
        assertTrue(output.contains("Credit Age"), "Credit Age missing");
        assertTrue(output.contains("Credit Mix"), "Credit Mix missing");
        assertTrue(output.contains("Recent Applications"), "Recent Applications missing");
        assertTrue(output.contains("TOP 3 PRIORITY ACTIONS"), "Top 3 actions section missing");
        assertTrue(output.contains("does not fetch bureau reports"), "Disclaimer missing");
    }

    private void testAffordabilityValidation() {
        LoanAffordabilityInput valid = new LoanAffordabilityInput(80_000, 10_000, 12_000);
        assertTrue(InputValidator.validateAffordabilityInput(valid).isEmpty(), "Valid input should pass");
        assertNotNull(InputValidator.validateMonthlyIncome(0), "Zero income should fail");
        assertNotNull(InputValidator.validateMonthlyIncome(-5_000), "Negative income should fail");
        assertNotNull(InputValidator.validateMonthlyIncome(Double.POSITIVE_INFINITY), "Infinite income should fail");
        assertNotNull(InputValidator.validateCurrentEmis(-1), "Negative current EMIs should fail");
        assertNull(InputValidator.validateCurrentEmis(0), "Zero current EMIs should pass");
        assertNotNull(InputValidator.validateProposedEmi(0), "Zero proposed EMI should fail");
        assertNotNull(InputValidator.validateProposedEmi(-100), "Negative proposed EMI should fail");
        assertTrue(!InputValidator.validateAffordabilityInput(null).isEmpty(), "Null affordability input should fail");
    }

    private void testAffordabilityRatings() {
        LoanAffordabilityService service = new LoanAffordabilityService();

        LoanAffordabilityResult exactSafe = service.evaluate(new LoanAffordabilityInput(100_000, 15_000, 20_000));
        assertEquals(AffordabilityRating.SAFE, exactSafe.rating(), "Exact 35% should be SAFE");
        assertEquals(20_000.0, exactSafe.maxSafeAdditionalEmi(), "Safe additional headroom should be 20,000");

        LoanAffordabilityResult riskyLow = service.evaluate(new LoanAffordabilityInput(100_000, 15_000, 20_100));
        assertEquals(AffordabilityRating.RISKY, riskyLow.rating(), "35.1% should be RISKY");

        LoanAffordabilityResult exactRisky = service.evaluate(new LoanAffordabilityInput(100_000, 20_000, 30_000));
        assertEquals(AffordabilityRating.RISKY, exactRisky.rating(), "Exact 50% should be RISKY");

        LoanAffordabilityResult avoid = service.evaluate(new LoanAffordabilityInput(100_000, 25_000, 26_000));
        assertEquals(AffordabilityRating.AVOID, avoid.rating(), "51% should be AVOID");
        assertTrue(avoid.recommendation().contains("10,000"), "Should mention safe new EMI headroom of 10,000");

        LoanAffordabilityResult deficit = service.evaluate(new LoanAffordabilityInput(50_000, 30_000, 25_000));
        assertEquals(AffordabilityRating.AVOID, deficit.rating(), "110% should be AVOID");
        assertTrue(deficit.reason().contains("5,000"), "Should show monthly shortfall of 5,000");

        LoanAffordabilityResult alreadyOver = service.evaluate(new LoanAffordabilityInput(50_000, 52_000, 8_000));
        assertEquals(AffordabilityRating.AVOID, alreadyOver.rating(), "Existing EMIs >= income should be AVOID");
        assertEquals(0.0, alreadyOver.maxSafeAdditionalEmi(), "Headroom should be 0 when already overextended");
    }

    private void testAffordabilityRejectsInvalid() {
        LoanAffordabilityService service = new LoanAffordabilityService();
        boolean threw = false;
        try {
            service.evaluate(new LoanAffordabilityInput(0, 5_000, 10_000));
        } catch (IllegalArgumentException ex) {
            threw = true;
        }
        assertTrue(threw, "Invalid affordability input should throw IllegalArgumentException");
    }

    private void testAffordabilityFormatterOutput() {
        LoanAffordabilityService service = new LoanAffordabilityService();
        LoanAffordabilityResult result = service.evaluate(new LoanAffordabilityInput(80_000, 20_000, 15_000));
        String output = new ReportFormatter().formatAffordability(result);

        assertTrue(output.contains("LOAN AFFORDABILITY CHECK"), "Header missing");
        assertTrue(output.contains("VERDICT: RISKY"), "Verdict missing");
        assertTrue(output.contains("43.8%"), "Total FOIR percentage missing");
        assertTrue(output.contains("Remaining Income"), "Remaining income missing");
        assertTrue(output.contains("DISCLAIMER:"), "Disclaimer missing");

        LoanAffordabilityResult deficitResult = service.evaluate(new LoanAffordabilityInput(50_000, 35_000, 20_000));
        String deficitOutput = new ReportFormatter().formatAffordability(deficitResult);
        assertTrue(deficitOutput.contains("VERDICT: AVOID"), "Avoid verdict missing");
        assertTrue(deficitOutput.contains("Monthly Shortfall"), "Shortfall line missing");
    }

    private CreditProfile profile(double limit, double used, int missed, double age, LoanType loanType, int apps) {
        return new CreditProfile(limit, used, missed, age, loanType, apps);
    }

    private void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (AssertionError | Exception ex) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + ex.getMessage());
        }
    }

    private void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private void assertNotNull(Object value, String message) {
        if (value == null) {
            throw new AssertionError(message);
        }
    }

    private void assertNull(Object value, String message) {
        if (value != null) {
            throw new AssertionError(message + " (expected null, got: " + value + ")");
        }
    }
}
