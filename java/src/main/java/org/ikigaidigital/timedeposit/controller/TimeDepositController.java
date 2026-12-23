package org.ikigaidigital.timedeposit.controller;

import org.ikigaidigital.timedeposit.controller.api.TimeDepositsApi;
import org.ikigaidigital.timedeposit.controller.mapping.TimeDepositResponseMapper;
import org.ikigaidigital.timedeposit.controller.resource.TimeDepositResponse;
import org.ikigaidigital.timedeposit.service.TimeDepositService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Implements the interface generated from openapi.yaml, which defines the paths and parameters.
 */
@RestController
class TimeDepositController implements TimeDepositsApi {
    private final TimeDepositService service;
    private final Clock clock;

    TimeDepositController(TimeDepositService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    @Override
    public ResponseEntity<List<TimeDepositResponse>> getTimeDeposits() {
        return ResponseEntity.ok(service.getTimeDeposits().stream()
                .map(TimeDepositResponseMapper::toResponse)
                .toList());
    }

    @Override
    public ResponseEntity<Void> updateBalances(LocalDate date) {
        service.updateBalances(date == null ? LocalDate.now(clock) : date);
        return ResponseEntity.noContent().build();
    }
}
