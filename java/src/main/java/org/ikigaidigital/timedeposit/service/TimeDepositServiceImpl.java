package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.timedeposit.dto.TimeDepositWithWithdrawals;
import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.ikigaidigital.timedeposit.repository.TimeDepositRepository;
import org.ikigaidigital.withdrawal.model.Withdrawal;
import org.ikigaidigital.withdrawal.service.WithdrawalService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
class TimeDepositServiceImpl implements TimeDepositService {
    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;
    private final WithdrawalService withdrawalService;

    TimeDepositServiceImpl(
            TimeDepositRepository repository, TimeDepositCalculator calculator, WithdrawalService withdrawalService) {
        this.repository = repository;
        this.calculator = calculator;
        this.withdrawalService = withdrawalService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDepositWithWithdrawals> getTimeDeposits() {
        Map<Integer, List<Withdrawal>> withdrawals = withdrawalService.getWithdrawalsByTimeDepositId();
        return repository.findAllByOrderById().stream()
                .map(deposit -> new TimeDepositWithWithdrawals(
                        deposit, withdrawals.getOrDefault(deposit.getId(), List.of())))
                .toList();
    }

    @Override
    @Transactional
    public void updateBalances(LocalDate asOfDate) {
        List<TimeDeposit> deposits = repository.findAllForUpdateByOrderById();
        calculator.updateBalance(deposits, asOfDate);
        repository.saveAll(deposits);
    }
}
