package org.ikigaidigital.timedeposit.dto;

import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.ikigaidigital.withdrawal.model.Withdrawal;

import java.util.List;

public record TimeDepositWithWithdrawals(TimeDeposit timeDeposit, List<Withdrawal> withdrawals) {
}
