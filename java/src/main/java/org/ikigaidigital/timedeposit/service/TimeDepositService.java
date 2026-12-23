package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.timedeposit.dto.TimeDepositWithWithdrawals;

import java.time.LocalDate;
import java.util.List;

public interface TimeDepositService {
    List<TimeDepositWithWithdrawals> getTimeDeposits();

    /**
     * Adds one month of interest to every deposit that is eligible on the given date.
     */
    void updateBalances(LocalDate asOfDate);
}
