package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.config.PostgresTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration")
@Import(PostgresTestConfiguration.class)
class FailedUpdateTest {
    @Autowired
    private TimeDepositService service;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void emptyTheTable() {
        jdbc.execute("DELETE FROM \"timeDeposits\"");
    }

    @Test
    void changesNoDepositWhenOneCannotBeSaved() {
        // With interest, the second balance no longer fits its column.
        jdbc.execute("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
                VALUES (1, 'basic', '2024-01-01', 1200.00),
                       (2, 'basic', '2024-01-01', 9999999999999.00)
                """);

        assertThatThrownBy(() -> service.updateBalances(LocalDate.of(2024, 3, 1)))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThat(service.getTimeDeposits()).first().satisfies(deposit -> {
            assertThat(deposit.timeDeposit().getBalance()).isEqualTo(1200.00);
            assertThat(deposit.timeDeposit().getLastInterestAppliedDate()).isNull();
        });
    }
}
