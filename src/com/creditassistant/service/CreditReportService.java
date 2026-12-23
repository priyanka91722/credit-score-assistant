package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.CreditReport;
import com.creditassistant.model.FactorAssessment;
import com.creditassistant.validation.InputValidator;

import java.util.Comparator;
import java.util.List;

/**
 * Orchestrates validation, evaluation of all credit factors, problem ranking,
 * and selection of up to 3 prioritised improvement actions.
 */
public class CreditReportService {

    public static final int MAX_TOP_ACTIONS = 3;

    private final List<FactorEvaluator> evaluators;

    public CreditReportService() {
        this(List.of(
                new PaymentHistoryEvaluator(),
                new CardUtilisationEvaluator(),
                new CreditAgeEvaluator(),
                new CreditMixEvaluator(),
                new RecentApplicationsEvaluator()
        ));
    }

    public CreditReportService(List<FactorEvaluator> evaluators) {
        this.evaluators = List.copyOf(evaluators);
    }

    /**
     * Generates a {@link CreditReport} for the supplied profile.
     *
     * @throws IllegalArgumentException if the profile fails validation
     */
    public CreditReport generateReport(CreditProfile profile) {
        List<String> errors = InputValidator.validateProfile(profile);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid credit profile: " + String.join(" ", errors));
        }

        List<FactorAssessment> assessments = evaluators.stream()
                .map(evaluator -> evaluator.evaluate(profile))
                .toList();

        List<FactorAssessment> topActions = assessments.stream()
                .filter(FactorAssessment::isProblemArea)
                .sorted(Comparator
                        .comparingInt(FactorAssessment::priorityScore)
                        .thenComparingInt(a -> a.rating().getSeverity())
                        .thenComparingInt(a -> a.factor().getPriorityWeight())
                        .reversed()
                        .thenComparingInt(a -> a.factor().ordinal()))
                .limit(MAX_TOP_ACTIONS)
                .toList();

        return new CreditReport(profile, assessments, topActions);
    }
}
