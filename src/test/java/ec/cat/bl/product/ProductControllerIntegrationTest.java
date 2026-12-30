package ec.cat.bl.product;

import ec.cat.bl.product.repository.ProductEntityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:products-test;DB_CLOSE_DELAY=-1",
        "app.delay-ms=0"
})
class ProductControllerIntegrationTest {

    private static final String PRODUCT_ID = "3f6c2a8e-6d1b-4c2e-9a77-1b2c3d4e5f60";
    private static final String OTHER_ID = "9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d";
    private static final String ISO_UTC_REGEX = "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductEntityRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void createShouldReturn201WithLocationAndSameUuid() throws Exception {
        String body = """
                {
                  "id": "%s",
                  "nombre": "Teclado mecánico",
                  "descripcion": "Switches rojos, distribución en español",
                  "precio": 59.90,
                  "stock": 25
                }
                """.formatted(PRODUCT_ID);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/products/" + PRODUCT_ID))
                .andExpect(jsonPath("$.id").value(PRODUCT_ID))
                .andExpect(jsonPath("$.nombre").value("Teclado mecánico"))
                .andExpect(jsonPath("$.descripcion").value("Switches rojos, distribución en español"))
                .andExpect(jsonPath("$.precio").value(59.90))
                .andExpect(jsonPath("$.stock").value(25));
    }

    @Test
    void createShouldReturn200WhenSameIdAndSameDataExistWithoutDuplicating() throws Exception {
        String firstBody = """
                {
                  "id": "%s",
                  "nombre": "Teclado mecánico",
                  "descripcion": "Switches rojos",
                  "precio": 59.90,
                  "stock": 25
                }
                """.formatted(PRODUCT_ID);

        String sameDataDifferentScale = """
                {
                  "id": "%s",
                  "nombre": "Teclado mecánico",
                  "descripcion": "Switches rojos",
                  "precio": 59.9,
                  "stock": 25
                }
                """.formatted(PRODUCT_ID);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sameDataDifferentScale))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PRODUCT_ID));

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void createShouldReturn409WithUnifiedErrorWhenSameIdHasDifferentData() throws Exception {
        String firstBody = """
                {
                  "id": "%s",
                  "nombre": "Teclado mecánico",
                  "descripcion": "Switches rojos",
                  "precio": 59.90,
                  "stock": 25
                }
                """.formatted(PRODUCT_ID);

        String differentData = """
                {
                  "id": "%s",
                  "nombre": "Teclado mecánico",
                  "descripcion": "Switches azules",
                  "precio": 69.90,
                  "stock": 10
                }
                """.formatted(PRODUCT_ID);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(firstBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(differentData))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Ya existe un producto con ese id y datos distintos"))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void createShouldReturn400WhenIdIsMissing() throws Exception {
        String body = """
                {
                  "nombre": "Mouse",
                  "precio": 15.50,
                  "stock": 5
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("id")))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void createShouldReturn400WhenIdIsNotValidUuid() throws Exception {
        String body = """
                {
                  "id": "no-es-un-uuid",
                  "nombre": "Mouse",
                  "precio": 15.50,
                  "stock": 5
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("id")))
                .andExpect(jsonPath("$.message", containsString("UUID")))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void createShouldReturn400WhenProductFieldsAreInvalid() throws Exception {
        String longDescription = "a".repeat(501);
        String body = """
                {
                  "id": "%s",
                  "nombre": "   ",
                  "descripcion": "%s",
                  "precio": 0,
                  "stock": -1
                }
                """.formatted(PRODUCT_ID, longDescription);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("nombre")))
                .andExpect(jsonPath("$.message", containsString("descripcion")))
                .andExpect(jsonPath("$.message", containsString("precio")))
                .andExpect(jsonPath("$.message", containsString("stock")))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void createShouldReturn400WhenPrecioHasMoreThanTwoDecimals() throws Exception {
        String body = """
                {
                  "id": "%s",
                  "nombre": "Cable USB-C",
                  "precio": 12.345,
                  "stock": 3
                }
                """.formatted(PRODUCT_ID);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("precio")))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void createShouldReturn400WhenJsonIsMalformed() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/products"));
    }

    @Test
    void findAllAndFindByIdShouldReturnExpectedResponses() throws Exception {
        createSampleProduct(PRODUCT_ID, "Monitor", 199.99, 10);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(PRODUCT_ID));

        mockMvc.perform(get("/products/{id}", PRODUCT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PRODUCT_ID))
                .andExpect(jsonPath("$.nombre").value("Monitor"));

        mockMvc.perform(get("/products/{id}", OTHER_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("El producto no existe"))
                .andExpect(jsonPath("$.path").value("/products/" + OTHER_ID));
    }

    @Test
    void updateShouldAllowOmittingIdAndAlwaysUseUrlId() throws Exception {
        createSampleProduct(PRODUCT_ID, "Monitor", 199.99, 10);

        String updateWithoutId = """
                {
                  "nombre": "Monitor 4K",
                  "descripcion": "Panel IPS",
                  "precio": 299.50,
                  "stock": 4
                }
                """;

        mockMvc.perform(put("/products/{id}", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateWithoutId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PRODUCT_ID))
                .andExpect(jsonPath("$.nombre").value("Monitor 4K"))
                .andExpect(jsonPath("$.descripcion").value("Panel IPS"))
                .andExpect(jsonPath("$.precio").value(299.50))
                .andExpect(jsonPath("$.stock").value(4));

        String updateWithDifferentBodyId = """
                {
                  "id": "id-distinto-que-se-ignora",
                  "nombre": "Monitor 5K",
                  "descripcion": null,
                  "precio": 499.00,
                  "stock": 0
                }
                """;

        mockMvc.perform(put("/products/{id}", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateWithDifferentBodyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PRODUCT_ID))
                .andExpect(jsonPath("$.nombre").value("Monitor 5K"))
                .andExpect(jsonPath("$.stock").value(0));
    }

    @Test
    void updateShouldReturn400ForInvalidFieldsAnd404WhenMissing() throws Exception {
        createSampleProduct(PRODUCT_ID, "Monitor", 199.99, 10);

        String invalidBody = """
                {
                  "nombre": "",
                  "precio": -5,
                  "stock": 1
                }
                """;

        mockMvc.perform(put("/products/{id}", PRODUCT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("nombre")))
                .andExpect(jsonPath("$.message", containsString("precio")))
                .andExpect(jsonPath("$.path").value("/products/" + PRODUCT_ID));

        String validBody = """
                {
                  "nombre": "Monitor",
                  "precio": 199.99,
                  "stock": 5
                }
                """;

        mockMvc.perform(put("/products/{id}", OTHER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/products/" + OTHER_ID));
    }

    @Test
    void deleteShouldReturn204WhenExistsAnd404WhenMissing() throws Exception {
        createSampleProduct(PRODUCT_ID, "Silla ergonómica", 120.00, 3);

        mockMvc.perform(delete("/products/{id}", PRODUCT_ID))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/products/{id}", PRODUCT_ID))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/products/{id}", PRODUCT_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.timestamp", matchesPattern(ISO_UTC_REGEX)))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/products/" + PRODUCT_ID));
    }

    private void createSampleProduct(String id, String nombre, double precio, int stock) throws Exception {
        String body = """
                {
                  "id": "%s",
                  "nombre": "%s",
                  "precio": %s,
                  "stock": %d
                }
                """.formatted(id, nombre, precio, stock);

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

}
