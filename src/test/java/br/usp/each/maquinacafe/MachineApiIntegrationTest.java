package br.usp.each.maquinacafe;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:maquina_cafe_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "operator.username=operador",
    "operator.password=senha-teste",
    "operator.token=token-teste"
})
@AutoConfigureMockMvc
class MachineApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void exposesFiveProductsOnMenu() throws Exception {
        mockMvc.perform(get("/produtos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].nome").value("Café expresso"))
            .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void acceptsValidCredit() throws Exception {
        mockMvc.perform(post("/credito")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"valor\":10.00}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.credito").value(10.0));
    }

    @Test
    void rejectsOperatorStockRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/operador/estoque"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void allowsOperatorStockRequestWithToken() throws Exception {
        mockMvc.perform(get("/operador/estoque")
                .header("Authorization", "Bearer token-teste"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(6));
    }
}
