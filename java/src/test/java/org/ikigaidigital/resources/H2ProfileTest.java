package org.ikigaidigital.resources;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class H2ProfileTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void runsBothEndpointsOnTheSeedData() throws Exception {
        mvc.perform(post("/time-deposits/balance-updates")).andExpect(status().isNoContent());

        mvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[0].balance").value(1201.00))
                .andExpect(jsonPath("$[0].withdrawals.length()").value(2))
                .andExpect(jsonPath("$[2].balance").value(1203.00))
                .andExpect(jsonPath("$[4].balance").value(1205.00));
    }
}
