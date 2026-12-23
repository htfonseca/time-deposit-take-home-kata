package org.ikigaidigital.withdrawal.service;

import org.ikigaidigital.withdrawal.model.Withdrawal;
import org.ikigaidigital.withdrawal.repository.WithdrawalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
class WithdrawalServiceImpl implements WithdrawalService {
    private final WithdrawalRepository repository;

    WithdrawalServiceImpl(WithdrawalRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Integer, List<Withdrawal>> getWithdrawalsByTimeDepositId() {
        return repository.findAllByOrderByDateAscIdAsc().stream()
                .collect(Collectors.groupingBy(Withdrawal::getTimeDepositId));
    }
}
