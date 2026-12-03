package cl.duoc.SonidoVivo_BackEnd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:sonidovivo-api-tests;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=isolated-context-test-secret-key-at-least-32-bytes"
})
class SonidoVivoApiIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void catalogoPublicoDevuelveDatosIniciales() throws Exception {
        mockMvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(51))));
    }

    @Test
    void registroLoginRefreshYLogoutFuncionanCorrectamente() throws Exception {
        String registerBody = """
                {
                  "nombre": "Lucía",
                  "email": "lucia.test@sonidovivo.cl",
                  "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol", is("CLIENTE")))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());

        String loginBody = """
                {
                  "email": "lucia.test@sonidovivo.cl",
                  "password": "Password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String refreshToken1 = loginJson.get("refreshToken").asText();

        MvcResult refreshResult = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken1 + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andReturn();

        JsonNode refreshJson = objectMapper.readTree(refreshResult.getResponse().getContentAsString());
        String refreshToken2 = refreshJson.get("refreshToken").asText();

        // Reutilizar el refresh token antiguo debe fallar
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken1 + "\"}"))
                .andExpect(status().isUnauthorized());

        // Logout revoca el nuevo token
        mockMvc.perform(post("/api/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken2 + "\"}"))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken2 + "\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void flujoCompletoDePedidosStockCancelacionYReporte() throws Exception {
        String tokenAdmin = iniciarSesion("admin@sonidovivo.cl", "Admin123");
        String tokenCliente = iniciarSesion("cliente@sonidovivo.cl", "Cliente123");
        String tokenVendedor = iniciarSesion("vendedor@sonidovivo.cl", "Vendedor123");

        // Vendedor actualiza stock de GA001 a 10
        mockMvc.perform(patch("/api/v1/productos/GA001/stock")
                        .header("Authorization", "Bearer " + tokenVendedor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stock\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(10)));

        // Cliente realiza una compra de 2 unidades de GA001
        MvcResult compraResult = mockMvc.perform(post("/api/v1/compras")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productoId\":\"GA001\",\"cantidad\":2}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado", is("PENDIENTE")))
                .andExpect(jsonPath("$.total", is(259980)))
                .andReturn();

        long pedidoId = objectMapper.readTree(compraResult.getResponse().getContentAsString()).get("id").asLong();

        // Stock de GA001 baja a 8
        mockMvc.perform(get("/api/v1/productos/GA001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(8)));

        // Cliente ve su compra
        mockMvc.perform(get("/api/v1/compras/mis-compras")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is((int) pedidoId)));

        // Reporte incluye la venta antes de cancelar
        mockMvc.perform(get("/api/v1/admin/dashboard?periodo=SEMANA")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOperaciones", is(1)))
                .andExpect(jsonPath("$.totalVendido", is(259980)))
                .andExpect(jsonPath("$.productosVendidos", is(2)));

        // Admin cancela el pedido y se restaura el stock
        mockMvc.perform(patch("/api/v1/compras/" + pedidoId + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estado\":\"CANCELADA\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("CANCELADA")));

        mockMvc.perform(get("/api/v1/productos/GA001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(10)));

        // Reporte excluye pedidos cancelados
        mockMvc.perform(get("/api/v1/admin/dashboard?periodo=SEMANA")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOperaciones", is(0)))
                .andExpect(jsonPath("$.totalVendido", is(0)));
    }

    @Test
    void adminPuedeGestionarProductosYUsuarios() throws Exception {
        String tokenAdmin = iniciarSesion("admin@sonidovivo.cl", "Admin123");

        String productoPayload = """
                {
                  "id": "TST001",
                  "nombre": "Guitarra Prueba",
                  "marca": "Fender",
                  "modelo": "Test",
                  "stock": 5,
                  "precio": 150000,
                  "descripcion": "Instrumento de prueba",
                  "categoria": { "nombre": "Guitarras Eléctricas" }
                }
                """;

        mockMvc.perform(post("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(productoPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is("TST001")));

        mockMvc.perform(delete("/api/v1/productos/TST001")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        String usuarioPayload = """
                {
                  "nombre": "Camila",
                  "email": "camila.admin@sonidovivo.cl",
                  "password": "Password123",
                  "rol": "VENDEDOR"
                }
                """;

        MvcResult userResult = mockMvc.perform(post("/api/v1/admin/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(usuarioPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rol", is("VENDEDOR")))
                .andReturn();

        long userId = objectMapper.readTree(userResult.getResponse().getContentAsString()).get("id").asLong();

        String updatePayload = """
                {
                  "nombre": "Camila Actualizada",
                  "email": "camila.admin@sonidovivo.cl",
                  "password": "",
                  "rol": "CLIENTE"
                }
                """;

        mockMvc.perform(put("/api/v1/admin/usuarios/" + userId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Camila Actualizada")))
                .andExpect(jsonPath("$.rol", is("CLIENTE")));

        mockMvc.perform(delete("/api/v1/admin/usuarios/" + userId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
    }

    private String iniciarSesion(String email, String password) throws Exception {
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
