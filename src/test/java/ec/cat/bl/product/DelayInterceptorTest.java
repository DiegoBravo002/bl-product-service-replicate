package ec.cat.bl.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:delay-test;DB_CLOSE_DELAY=-1",
        "app.delay-ms=250"
})
class DelayInterceptorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldDelayResponsesAccordingToAppDelayMs() throws Exception {
        long startNanos = System.nanoTime();

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk());

        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000;
        assertTrue(elapsedMs >= 200,
                "Se esperaba un retardo >= 200 ms por app.delay-ms=250, pero tardó " + elapsedMs + " ms");
    }

}
