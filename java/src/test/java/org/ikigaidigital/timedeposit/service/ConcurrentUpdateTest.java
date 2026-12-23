package org.ikigaidigital.timedeposit.service;

import org.ikigaidigital.config.PostgresTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration")
@Import(PostgresTestConfiguration.class)
class ConcurrentUpdateTest {
    private static final LocalDate AS_OF = LocalDate.of(2024, 3, 1);

    @Autowired
    private TimeDepositService service;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void emptyTheTable() {
        jdbc.execute("DELETE FROM \"timeDeposits\"");
    }

    @Test
    void doesNotLoseAnUpdateThatOverlapsAnother() throws Exception {
        jdbc.execute("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
                VALUES (1, 'basic', '2024-01-01', 1200.00)
                """);

        CompletableFuture<Void> second = transaction.execute(status -> {
            service.updateBalances(AS_OF);
            CompletableFuture<Void> overlapping = CompletableFuture.runAsync(() -> service.updateBalances(AS_OF));
            waitUntilBlockedByTheFirstUpdate();
            return overlapping;
        });
        second.get(10, TimeUnit.SECONDS);

        assertThat(service.getTimeDeposits().get(0).timeDeposit().getBalance()).isEqualTo(1202.00);
    }

    private void waitUntilBlockedByTheFirstUpdate() {
        Instant deadline = Instant.now().plus(Duration.ofSeconds(10));
        while (blockedSessions() == 0) {
            assertThat(Instant.now()).as("second update should wait for the first").isBefore(deadline);
            Thread.onSpinWait();
        }
    }

    private int blockedSessions() {
        // PostgreSQL caches activity statistics for the length of a transaction.
        jdbc.execute("SELECT pg_stat_clear_snapshot()");
        return jdbc.queryForObject(
                "SELECT count(*) FROM pg_stat_activity WHERE wait_event_type = 'Lock'", Integer.class);
    }
}
