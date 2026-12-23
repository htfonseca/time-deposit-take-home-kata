package org.ikigaidigital.timedeposit.repository;

import jakarta.persistence.LockModeType;
import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;

public interface TimeDepositRepository extends JpaRepository<TimeDeposit, Integer> {
    List<TimeDeposit> findAllByOrderById();

    /**
     * Locks the deposits until the current transaction ends, so that concurrent updates run one
     * after the other.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<TimeDeposit> findAllForUpdateByOrderById();
}
