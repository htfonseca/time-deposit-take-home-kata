package org.ikigaidigital.timedeposit.controller.resource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TimeDepositResponse(
        int id,
        String planType,
        BigDecimal balance,
        LocalDate openedDate,
        LocalDate lastInterestAppliedDate,
        List<WithdrawalResponse> withdrawals) {
}
