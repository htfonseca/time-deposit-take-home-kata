package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.ikigaidigital.timedeposit.service.interest.InterestRule;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TimeDepositCalculator {
    private final Map<String, InterestRule> rulesByPlanType;

    public TimeDepositCalculator(List<InterestRule> rules) {
        this.rulesByPlanType = rules.stream()
                .collect(Collectors.toMap(InterestRule::planType, Function.identity()));
    }

    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (TimeDeposit deposit : xs) {
            double interest = monthlyInterest(deposit, asOfDate);

            deposit.setBalance(deposit.getBalance() + roundToCents(interest));
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }

    private double monthlyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        InterestRule rule = rulesByPlanType.get(deposit.getPlanType());
        if (rule == null) {
            return 0;
        }
        long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
        return rule.monthlyInterest(deposit, ageInDays);
    }

    private static double roundToCents(double amount) {
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
