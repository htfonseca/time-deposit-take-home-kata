package org.ikigaidigital.withdrawal.service;

import org.ikigaidigital.withdrawal.model.Withdrawal;

import java.util.List;
import java.util.Map;

public interface WithdrawalService {
    /**
     * Returns the withdrawals of each time deposit, oldest first. Deposits without withdrawals are
     * left out.
     */
    Map<Integer, List<Withdrawal>> getWithdrawalsByTimeDepositId();
}
