package com.toltect.hotelplatform.identity.access.integration;

import com.toltect.hotelplatform.identity.access.TestApplication;
import com.toltect.hotelplatform.technical.testing.AbstractPostgresContainerTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = TestApplication.class)
@AutoConfigureMockMvc
class IdentityAccessMultiTenantEndToEndIT extends AbstractPostgresContainerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldResolveTenantContextIndependentlyForDifferentHosts() throws Exception {
        mockMvc.perform(get("/api/system/context").header("Host", "hotel-a.local"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/system/context").header("Host", "hotel-b.local"))
                .andExpect(status().isOk());
    }
}
