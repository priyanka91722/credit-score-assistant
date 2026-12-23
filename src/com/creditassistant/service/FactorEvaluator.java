package com.creditassistant.service;

import com.creditassistant.model.CreditProfile;
import com.creditassistant.model.FactorAssessment;

/**
 * Strategy interface for evaluating a single credit factor from a validated {@link CreditProfile}.
 */
public interface FactorEvaluator {
    FactorAssessment evaluate(CreditProfile profile);
}
