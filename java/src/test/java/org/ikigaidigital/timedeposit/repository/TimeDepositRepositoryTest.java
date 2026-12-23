package org.ikigaidigital.timedeposit.repository;

import jakarta.persistence.EntityManager;
import org.ikigaidigital.config.PostgresTestConfiguration;
import org.ikigaidigital.timedeposit.model.TimeDeposit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.flyway.locations=classpath:db/migration")
@Import(PostgresTestConfiguration.class)
class TimeDepositRepositoryTest {
    @Autowired
    private TimeDepositRepository repository;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void insertDeposits() {
        jdbc.execute("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (2, 'premium', '2024-02-01', '2024-05-01', 500.10),
                       (1, 'basic', '2024-01-01', NULL, 1234567.00)
                """);
    }

    @Test
    void findsAllDepositsOrderedById() {
        assertThat(repository.findAllByOrderById()).usingRecursiveFieldByFieldElementComparator().containsExactly(
                new TimeDeposit(1, "basic", 1234567.00, LocalDate.of(2024, 1, 1), null),
                new TimeDeposit(2, "premium", 500.10, LocalDate.of(2024, 2, 1), LocalDate.of(2024, 5, 1)));
    }

    @Test
    void savesBalanceAndLastInterestDate() {
        List<TimeDeposit> deposits = repository.findAllByOrderById();
        deposits.get(0).setBalance(1235595.81);
        deposits.get(0).setLastInterestAppliedDate(LocalDate.of(2024, 6, 1));

        repository.saveAll(deposits);
        writeToDatabase();

        assertThat(repository.findAllByOrderById()).usingRecursiveFieldByFieldElementComparator()
                .containsExactlyElementsOf(deposits);
    }

    @Test
    void storesWholeCentsWhenTheDoubleIsNotExact() {
        List<TimeDeposit> deposits = repository.findAllByOrderById();
        deposits.get(0).setBalance(0.1 + 0.2);

        repository.saveAll(deposits);
        writeToDatabase();

        assertThat(jdbc.queryForObject("SELECT \"balance\" FROM \"timeDeposits\" WHERE \"id\" = 1", BigDecimal.class))
                .isEqualTo(new BigDecimal("0.30"));
    }

    private void writeToDatabase() {
        entityManager.flush();
        entityManager.clear();
    }
}
