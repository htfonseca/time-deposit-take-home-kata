package org.ikigaidigital.withdrawal.repository;

import org.ikigaidigital.config.PostgresTestConfiguration;
import org.ikigaidigital.withdrawal.model.Withdrawal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.flyway.locations=classpath:db/migration")
@Import(PostgresTestConfiguration.class)
class WithdrawalRepositoryTest {
    @Autowired
    private WithdrawalRepository repository;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void findsAllWithdrawalsOldestFirst() {
        jdbc.execute("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
                VALUES (1, 'basic', '2024-01-01', 1200.00), (2, 'premium', '2024-01-01', 1200.00)
                """);
        jdbc.execute("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (10, 1, 20.55, '2024-03-02'), (11, 2, 5.00, '2024-03-02'), (12, 1, 100.00, '2024-03-01')
                """);

        assertThat(repository.findAllByOrderByDateAscIdAsc()).usingRecursiveFieldByFieldElementComparator().containsExactly(
                new Withdrawal(12, 1, new BigDecimal("100.00"), LocalDate.of(2024, 3, 1)),
                new Withdrawal(10, 1, new BigDecimal("20.55"), LocalDate.of(2024, 3, 2)),
                new Withdrawal(11, 2, new BigDecimal("5.00"), LocalDate.of(2024, 3, 2)));
    }
}
