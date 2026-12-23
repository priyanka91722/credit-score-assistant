# Credit Score Improvement Assistant (Java CLI)

A simple, rule-based Java console application that helps first-time borrowers, salaried individuals, and people rebuilding credit understand which habits may be affecting their credit profile and what to fix first.

> **Disclaimer:** This prototype uses user-entered data and rule-based logic. It does **not** fetch credit bureau reports, calculate a CIBIL score, or guarantee score improvement.

> **Interactive Presentation & Live Simulator:** Open [`docs/presentation.html`](docs/presentation.html) in any browser (download or view via GitHub Pages) for a **7-slide walkthrough** covering the problem, architecture flow diagram, scoring logic, **live interactive simulators** (Credit Assessment + Loan Affordability), edge cases, and roadmap — plus a **Print / Save PDF** button.

## Features

- **Input validation** for credit card limit/usage, missed payments, account age, running loan status, and recent applications.
- **Factor-by-factor rating** (`EXCELLENT`, `GOOD`, `FAIR`, `POOR`, `CRITICAL`) across all five factors:
  1. Payment History
  2. Card Utilisation (includes exact paydown hint to drop under 30%)
  3. Credit Age
  4. Credit Mix
  5. Recent Applications
- **Clear reason** explaining every rating.
- **Prioritised Top 3 Actions** ranked by `severity × impact weight` (tie-broken by severity, then weight).
- **Can I Afford This Loan?** check using monthly income, current EMIs, and proposed EMI to classify a new loan as `Safe`, `Risky`, or `Avoid` (with safe EMI headroom guidance).
- **Readable terminal report** plus a built-in demo profile option.
- **Zero external dependencies** — runs with standard JDK 17/21 (`javac` and `java`).

## How It Works (Flow Diagram)

```mermaid
flowchart TD
    Start["Start Application (Main.java)"] --> Menu["Main Menu"]

    Menu -->|"Option 1 or 3"| ProfileIn["Credit Details Input<br/>(Card limit/used, Missed payments,<br/>Oldest age, Loan type, Recent apps)"]
    ProfileIn --> ValidateP["InputValidator<br/>(Retry until valid)"]
    ValidateP --> Profile["CreditProfile Record"]

    Profile --> E1["PaymentHistoryEvaluator<br/>(Weight 35)"]
    Profile --> E2["CardUtilisationEvaluator<br/>(Weight 30)"]
    Profile --> E3["CreditAgeEvaluator<br/>(Weight 15)"]
    Profile --> E4["CreditMixEvaluator<br/>(Weight 10)"]
    Profile --> E5["RecentApplicationsEvaluator<br/>(Weight 10)"]

    E1 --> Rank["CreditReportService<br/>Rank problems by severity x weight<br/>Select top 3 actions"]
    E2 --> Rank
    E3 --> Rank
    E4 --> Rank
    E5 --> Rank

    Rank --> FormatP["ReportFormatter<br/>(Ratings, Reasons, Top 3 Actions, Disclaimer)"]

    Menu -->|"Option 2"| AffordIn["Loan Details Input<br/>(Monthly income, Current EMIs, Proposed EMI)"]
    AffordIn --> ValidateA["InputValidator<br/>(Retry until valid)"]
    ValidateA --> AffordSvc["LoanAffordabilityService<br/>FOIR = (Current + Proposed) / Income"]
    AffordSvc -->|"<= 35%"| Safe["SAFE"]
    AffordSvc -->|"> 35% to 50%"| Risky["RISKY"]
    AffordSvc -->|"> 50%"| Avoid["AVOID"]
    Safe --> FormatA["ReportFormatter<br/>(Verdict, Headroom/Shortfall, Advice)"]
    Risky --> FormatA
    Avoid --> FormatA

    FormatP --> End["Display Terminal Report"]
    FormatA --> End
```

## Project Structure

```text
credit-score-assistant/
├── README.md
├── docs/
│   └── presentation.html               # Standalone 7-slide deck & live simulator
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

## Sample Output

### 1. Credit Score Improvement Report (Demo Profile — Menu Option `3`)

```text
============================================================================
                      CREDIT SCORE IMPROVEMENT REPORT
============================================================================
ENTERED CREDIT DETAILS
  - Credit Card      : Rs. 72,000 used of Rs. 100,000 limit (72.0%)
  - Missed Payments  : 2 (last 12 months)
  - Oldest Account   : 1.5 year(s)
  - Running Loan     : Unsecured loan (e.g., Personal, Consumer, Education)
  - Recent Apps      : 4 (last 6 months)
----------------------------------------------------------------------------
OVERALL HABIT CHECK: Needs Immediate Attention
----------------------------------------------------------------------------
FACTOR                 YOUR DATA              RATING       INDICATOR
----------------------------------------------------------------------------
Payment History        2 missed (12 mo)       POOR         [##---] Risk
  Reason: Two missed or late payments signal inconsistent repayment habits.

Card Utilisation       72.0% used             POOR         [##---] Risk
  Reason: High card utilisation (72.0% used) suggests heavy reliance on
          revolving credit.

Credit Age             1.5 yrs                FAIR         [###--] Watch
  Reason: Credit history is still developing (1 to under 3 years).

Credit Mix             Card + Unsecured loan  GOOD         [####-] Healthy
  Reason: Good blend of revolving credit and instalment loan, though all
          active credit is currently unsecured.

Recent Applications    4 apps (6 mo)          POOR         [##---] Risk
  Reason: Multiple applications in 6 months (4) suggest frequent credit
          seeking.

----------------------------------------------------------------------------
TOP 3 PRIORITY ACTIONS (RANKED BY IMPACT)

  1. [POOR] Payment History
     Action: Clear all overdue dues immediately, turn on auto-pay, and build
             6+ consecutive months of on-time payments.

  2. [POOR] Card Utilisation
     Action: Reduce your card balance by at least Rs. 42,000 to get below
             30%, and pause non-essential card spends until paid down.

  3. [POOR] Recent Applications
     Action: Avoid submitting new credit applications for at least 6 months
             and compare eligibility before applying again.
----------------------------------------------------------------------------
DISCLAIMER: This prototype uses user-entered data and rule-based logic. It
            does not fetch bureau reports, calculate a CIBIL score, or
            guarantee score improvement.
============================================================================
```

### 2. "Can I Afford This Loan?" Check (Menu Option `2`)

Input: Monthly income `Rs. 80,000`, current EMIs `Rs. 20,000`, proposed new EMI `Rs. 15,000`.

```text
============================================================================
                          LOAN AFFORDABILITY CHECK
============================================================================
ENTERED DETAILS
  - Monthly Income     : Rs. 80,000
  - Current EMIs       : Rs. 20,000 (25.0% of income)
  - Proposed New EMI   : Rs. 15,000
  - Total Monthly EMIs : Rs. 35,000 (43.8% of income)
  - Remaining Income   : Rs. 45,000 / month
----------------------------------------------------------------------------
VERDICT: RISKY      [###--] Tight monthly budget
----------------------------------------------------------------------------
  Reason: Total EMIs take up 43.8% of your monthly income (above 35% but
          within 50%), leaving Rs. 45,000 for everything else.

  Recommendation: To stay in the Safe range (<= 35%), keep the new EMI at or
                  below Rs. 8,000 (consider a smaller loan, larger down
                  payment, or clearing an existing EMI first).
----------------------------------------------------------------------------
DISCLAIMER: This check uses simple FOIR thresholds (<=35% Safe, 35-50%
            Risky, >50% Avoid) on user-entered figures. It does not
            guarantee loan approval or account for taxes, rent, or other
            personal expenses.
============================================================================
```

