package com.gustavo.minicrm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Verifica que o preflight CORS de um PATCH é respondido com 200 e os
 * cabeçalhos corretos no perfil demo com uma origem permitida configurada.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@TestPropertySource(properties = "CORS_ALLOWED_ORIGINS=http://localhost:4200")
class CorsPreflightTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void preflight_patch_clientes_retorna200_e_headersCorretos() throws Exception {
        mockMvc.perform(
                options("/clientes")
                        .header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "PATCH")
                        .header("Access-Control-Request-Headers", "Content-Type")
        )
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Methods",
                        org.hamcrest.Matchers.containsString("PATCH")));
    }
}
