package com.toltect.hotelplatform.finance.integration;

import com.toltect.hotelplatform.finance.TestApplication;
import com.toltect.hotelplatform.technical.testing.AbstractPostgresContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestApplication.class)
@AutoConfigureMockMvc
class FinanceClosingWorkflowMultiTenantIT extends AbstractPostgresContainerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldStartClosingWorkflowWithinResolvedTenant() throws Exception {
        String body = "{\"tenantId\":\"00000000-0000-0000-0000-000000000001\",\"periodId\":\"00000000-0000-0000-0000-000000000010\",\"requestedBy\":\"00000000-0000-0000-0000-000000000099\"}";
        mockMvc.perform(post("/api/finance/period-closing/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Host", "hotel-a.local")
                        .content(body))
                .andExpect(status().is2xxSuccessful());
    }
}
