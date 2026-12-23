package org.ikigaidigital.timedeposit.controller.mapping;

import org.ikigaidigital.timedeposit.controller.resource.TimeDepositResponse;
import org.ikigaidigital.timedeposit.controller.resource.WithdrawalResponse;
import org.ikigaidigital.timedeposit.dto.TimeDepositWithWithdrawals;
import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.ikigaidigital.withdrawal.model.Withdrawal;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class TimeDepositResponseMapper {
    private static final int MONEY_SCALE = 2;

    private TimeDepositResponseMapper() {
    }

    public static TimeDepositResponse toResponse(TimeDepositWithWithdrawals dto) {
        TimeDeposit deposit = dto.timeDeposit();
        return new TimeDepositResponse(
                deposit.getId(),
                deposit.getPlanType(),
                toMoney(deposit.getBalance()),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                dto.withdrawals().stream().map(TimeDepositResponseMapper::toResponse).toList());
    }

    private static WithdrawalResponse toResponse(Withdrawal withdrawal) {
        return new WithdrawalResponse(withdrawal.getId(), withdrawal.getAmount(), withdrawal.getDate());
    }

    // A large double would otherwise be written as 1.23E7.
    private static BigDecimal toMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
