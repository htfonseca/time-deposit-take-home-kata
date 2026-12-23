package org.ikigaidigital.resources;

import org.ikigaidigital.config.PostgresTestConfiguration;
import org.ikigaidigital.timedeposit.service.TimeDepositService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class SeedDataTest {
    @Autowired
    private TimeDepositService service;

    @Test
    void startsWithSeededDepositsOfEveryPlan() {
        assertThat(service.getTimeDeposits())
                .hasSize(6)
                .extracting(deposit -> deposit.timeDeposit().getPlanType())
                .contains("basic", "student", "premium");
    }
}
