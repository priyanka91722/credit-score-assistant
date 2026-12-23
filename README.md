# Credit Score Improvement Assistant (Java CLI)

A simple, rule-based Java console application that helps first-time borrowers, salaried individuals, and people rebuilding credit understand which habits may be affecting their credit profile and what to fix first.

> **Disclaimer:** This prototype uses user-entered data and rule-based logic. It does **not** fetch credit bureau reports, calculate a CIBIL score, or guarantee score improvement.

## Features

- **Input validation** for credit card limit/usage, missed payments, account age, running loan status, and recent applications.
- **Factor-by-factor rating** (`EXCELLENT`, `GOOD`, `FAIR`, `POOR`, `CRITICAL`) across all five factors:
  1. Payment History
  2. Card Utilisation (includes exact paydown hint to drop under 30%)
  3. Credit Age
  4. Credit Mix
  5. Recent Applications
- **Clear reason** explaining every rating.
- **Prioritised Top 3 Actions** ranked by `severity × impact weight` (with higher-weight tie-breaking).
- **Can I Afford This Loan?** check using monthly income, current EMIs, and proposed EMI to classify a new loan as `Safe`, `Risky`, or `Avoid` (with safe EMI headroom guidance).
- **Readable terminal report** plus a built-in demo profile option.
- **Zero external dependencies** — runs with standard JDK 17/21 (`javac` and `java`).

## Project Structure

```text
credit-score-assistant/
├── README.md
└── src/com/creditassistant/
    ├── Main.java                       # Interactive CLI menu & user prompts
    ├── model/
    │   ├── AffordabilityRating.java    # SAFE / RISKY / AVOID labels
    │   ├── CreditProfile.java          # Validated user inputs (Java record)
    │   ├── CreditReport.java           # Final report & overall habit summary
    │   ├── FactorAssessment.java       # Per-factor rating, reason & action
    │   ├── FactorName.java             # The 5 factors and prioritisation weights
    │   ├── LoanAffordabilityInput.java # Income & EMI inputs (Java record)
    │   ├── LoanAffordabilityResult.java# Verdict, headroom & advice
    │   ├── LoanType.java               # NONE / SECURED / UNSECURED / BOTH
    │   └── Rating.java                 # EXCELLENT .. CRITICAL with severity
    ├── validation/
    │   └── InputValidator.java         # Reusable field & profile validation
    ├── service/
    │   ├── FactorEvaluator.java        # Strategy interface for factor rules
    │   ├── PaymentHistoryEvaluator.java
    │   ├── CardUtilisationEvaluator.java
    │   ├── CreditAgeEvaluator.java
    │   ├── CreditMixEvaluator.java
    │   ├── RecentApplicationsEvaluator.java
    │   ├── CreditReportService.java    # Evaluation orchestration & ranking
    │   └── LoanAffordabilityService.java# FOIR-based Safe / Risky / Avoid check
    ├── cli/
    │   ├── ConsoleInputReader.java     # Safe retry-loop Scanner wrapper
    │   └── ReportFormatter.java        # Clean ASCII report renderer
    └── test/
        └── CreditAssistantTest.java    # Built-in unit test runner
```

## Compile & Run

From the `credit-score-assistant` directory:

```bash
# Compile all source files
javac -d out $(find src -name "*.java")

# Run the interactive CLI application
java -cp out com.creditassistant.Main

# Run the built-in unit test suite
java -cp out com.creditassistant.test.CreditAssistantTest
```

## Rating Logic Overview

Problems rated `FAIR` (severity 2), `POOR` (severity 3), or `CRITICAL` (severity 4) are ranked using:

```text
priorityScore = rating.severity × factor.priorityWeight
```

Equal scores tie-break by higher `rating.severity`, then higher `priorityWeight`.

| Factor | Weight | Excellent | Good | Fair | Poor | Critical |
| --- | --- | --- | --- | --- | --- | --- |
| Payment History | 35 | 0 missed (with history) | — | 1 missed / no history | 2 missed | 3+ missed |
| Card Utilisation | 30 | ≤ 10% | 10–30% | 30–50% / no card | 50–100% | > 100% (over limit) |
| Credit Age | 15 | 5+ yrs | 3–<5 yrs | 1–<3 yrs | <1 yr | — |
| Credit Mix | 10 | Card + secured loan | Card + unsecured loan | Card only / secured only | None / unsecured only | — |
| Recent Applications | 10 | 0 apps | 1 app | 2 apps | 3–4 apps | 5+ apps |

## "Can I Afford This Loan?" Thresholds (FOIR)

Total monthly obligation ratio:

```text
FOIR (%) = ((currentMonthlyEmis + proposedMonthlyEmi) / monthlyIncome) × 100
```

| Total EMI / Income Ratio | Verdict | Guidance |
| --- | --- | --- |
| ≤ 35% | **Safe** | Comfortable room left for household expenses and savings |
| > 35% to 50% | **Risky** | Tight budget; shows maximum EMI to stay within 35% |
| > 50% (or > 100% deficit) | **Avoid** | Overstretched obligation; shows shortfall if exceeding income |
