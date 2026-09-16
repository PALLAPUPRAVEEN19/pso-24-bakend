package soa.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import soa.util.JwtUtil;

@SpringBootTest
@AutoConfigureMockMvc
public class InvoiceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void testGetAllBills_WithoutToken_ReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/bills"))
                .andExpect(status().isForbidden());
    }

    @Test
    void testGetAllBills_WithValidToken_ReturnsSuccess() throws Exception {
        String token = jwtUtil.generateToken("accountant@example.com", "ADMIN");

        mockMvc.perform(get("/api/bills")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
