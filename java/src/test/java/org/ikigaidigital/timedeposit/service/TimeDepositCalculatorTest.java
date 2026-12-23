package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.ikigaidigital.timedeposit.service.interest.BasicInterestRule;
import org.ikigaidigital.timedeposit.service.interest.PremiumInterestRule;
import org.ikigaidigital.timedeposit.service.interest.StudentInterestRule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pins the behaviour of the production calculator. Expected values are literals recorded
 * from the original implementation, so any change in results fails here.
 */
class TimeDepositCalculatorTest {
    private static final LocalDate OPENED = LocalDate.of(2024, 1, 1);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator(List.of(
            new BasicInterestRule(), new StudentInterestRule(), new PremiumInterestRule()));

    @ParameterizedTest(name = "{0} at {1} days -> {2}")
    @CsvSource({
            "basic,   31,   1235595.81",
            "basic,   366,  1235595.81",
            "basic,   1000, 1235595.81",
            "student, 31,   1237653.42",
            "student, 365,  1237653.42",
            "premium, 46,   1239711.03",
            "premium, 1000, 1239711.03"
    })
    void addsOneMonthOfInterestAndRecordsTheDate(String planType, int age, double expectedBalance) {
        TimeDeposit deposit = deposit(planType, 1234567.00);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(age));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(OPENED.plusDays(age));
    }

    @ParameterizedTest(name = "{0} at {1} days earns nothing")
    @CsvSource({
            "basic,   0",
            "basic,   30",
            "student, 30",
            "student, 366",
            "premium, 30",
            "premium, 31",
            "premium, 45",
            "unknown, 60"
    })
    void leavesDepositUntouchedWhenNoInterestIsDue(String planType, int age) {
        TimeDeposit deposit = deposit(planType, 1234567.00);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(age));

        assertThat(deposit.getBalance()).isEqualTo(1234567.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    /**
     * On paper all of these earn an amount ending in exactly half a cent. The original double
     * arithmetic can land just above or just below it, which decides the rounding. 150.00 earns
     * exactly 0.125 even as a double, so it pins half-up against half-even.
     */
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({
            "6.00,   6.01",
            "18.00,  18.01",
            "30.00,  30.02",
            "126.00, 126.10",
            "150.00, 150.13"
    })
    void keepsTheRoundingOfTheOriginalDoubleArithmetic(double balance, double expectedBalance) {
        TimeDeposit deposit = deposit("basic", balance);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Test
    void recordsTheDateEvenWhenInterestRoundsToZero() {
        TimeDeposit deposit = deposit("basic", 1.00);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));

        assertThat(deposit.getBalance()).isEqualTo(1.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 3, 1));
    }

    @Test
    void chargesInterestOnANegativeBalanceWithoutRecordingTheDate() {
        TimeDeposit deposit = deposit("basic", -1200.00);

        calculator.updateBalance(List.of(deposit), OPENED.plusDays(60));

        assertThat(deposit.getBalance()).isEqualTo(-1201.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void keepsThePreviousDateWhenNoInterestIsDue() {
        TimeDeposit deposit = new TimeDeposit(1, "student", 1000.00, OPENED, LocalDate.of(2024, 12, 31));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 1, 1));

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 12, 31));
    }

    @Test
    void addsInterestAgainWhenRunTwiceForTheSameDate() {
        TimeDeposit deposit = deposit("basic", 1200.00);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));
        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 3, 1));

        assertThat(deposit.getBalance()).isEqualTo(1202.00);
    }

    @Test
    void updatesEveryDepositInTheList() {
        TimeDeposit basic = deposit("basic", 1200.00);
        TimeDeposit student = deposit("student", 1200.00);
        TimeDeposit premium = deposit("premium", 1200.00);

        calculator.updateBalance(List.of(basic, student, premium), LocalDate.of(2024, 3, 1));

        assertThat(List.of(basic, student, premium))
                .extracting(TimeDeposit::getBalance)
                .containsExactly(1201.00, 1203.00, 1205.00);
    }

    private static TimeDeposit deposit(String planType, double balance) {
        return new TimeDeposit(1, planType, balance, OPENED);
    }
}
