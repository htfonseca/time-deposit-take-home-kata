package org.ikigaidigital.timedeposit.service.interest;

import org.ikigaidigital.timedeposit.model.TimeDeposit;

/**
 * How one plan type earns interest. Supporting a new plan means adding an implementation.
 */
public interface InterestRule {
    String planType();

    /**
     * Returns the unrounded interest for one month, or 0 when none is due.
     */
    double monthlyInterest(TimeDeposit deposit, long ageInDays);
}
