package org.ikigaidigital.timedeposit.controller;

import org.ikigaidigital.config.PostgresTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration")
@AutoConfigureMockMvc
@Import({PostgresTestConfiguration.class, TimeDepositApiTest.FixedClock.class})
@Transactional
class TimeDepositApiTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private JdbcTemplate jdbc;

    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock today() {
            return Clock.fixed(Instant.parse("2024-02-15T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    @BeforeEach
    void insertDeposits() {
        jdbc.execute("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (1, 'basic', '2024-01-01', NULL, 12345678.00),
                       (2, 'student', '2024-01-01', NULL, 1200.00),
                       (3, 'premium', '2024-01-01', '2023-12-31', 1200.00)
                """);
        jdbc.execute("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (7, 1, 100.50, '2024-01-20')
                """);
    }

    @Test
    void returnsAllDeposits() throws Exception {
        mvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"id": 1, "planType": "basic", "balance": 12345678.00, "openedDate": "2024-01-01",
                           "lastInterestAppliedDate": null,
                           "withdrawals": [{"id": 7, "amount": 100.50, "date": "2024-01-20"}]},
                          {"id": 2, "planType": "student", "balance": 1200.00, "openedDate": "2024-01-01",
                           "lastInterestAppliedDate": null, "withdrawals": []},
                          {"id": 3, "planType": "premium", "balance": 1200.00, "openedDate": "2024-01-01",
                           "lastInterestAppliedDate": "2023-12-31", "withdrawals": []}
                        ]
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void updatesBalancesAsOfTheGivenDate() throws Exception {
        mvc.perform(post("/time-deposits/balance-updates").param("date", "2024-02-16"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/time-deposits"))
                .andExpect(jsonPath("$[0].balance").value(12355966.07))
                .andExpect(jsonPath("$[1].balance").value(1203.00))
                .andExpect(jsonPath("$[2].balance").value(1205.00))
                .andExpect(jsonPath("$[2].lastInterestAppliedDate").value("2024-02-16"));
    }

    @Test
    void updatesBalancesAsOfTodayWhenNoDateIsGiven() throws Exception {
        mvc.perform(post("/time-deposits/balance-updates"))
                .andExpect(status().isNoContent());

        mvc.perform(get("/time-deposits"))
                .andExpect(jsonPath("$[1].balance").value(1203.00))
                .andExpect(jsonPath("$[1].lastInterestAppliedDate").value("2024-02-15"))
                .andExpect(jsonPath("$[2].balance").value(1200.00))
                .andExpect(jsonPath("$[2].lastInterestAppliedDate").value("2023-12-31"));
    }

    @Test
    void exposesExactlyTwoEndpoints() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths", aMapWithSize(2)))
                .andExpect(jsonPath("$.paths['/time-deposits']", aMapWithSize(1)))
                .andExpect(jsonPath("$.paths['/time-deposits'].get").exists())
                .andExpect(jsonPath("$.paths['/time-deposits/balance-updates']", aMapWithSize(1)))
                .andExpect(jsonPath("$.paths['/time-deposits/balance-updates'].post.parameters[0].required")
                        .value(false));
    }

    @Test
    void swaggerShowsTheContract() throws Exception {
        mvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(jsonPath("$.url").value("/openapi.yaml"));
        mvc.perform(get("/openapi.yaml"))
                .andExpect(status().isOk());
    }
}
