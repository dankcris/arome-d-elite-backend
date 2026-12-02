package cl.aromedelite.api.controller;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.aromedelite.api.model.Producto;
import cl.aromedelite.api.model.Rol;
import cl.aromedelite.api.model.Usuario;
import cl.aromedelite.api.repository.ProductoRepository;
import cl.aromedelite.api.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

// Prueba de integración: levanta toda la aplicación (filtro JWT, seguridad, controladores y base H2 en memoria)
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegracionTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UsuarioRepository usuarios;
    @Autowired ProductoRepository productos;
    @Autowired PasswordEncoder encoder;

    @BeforeEach
    void datos() {
        if (!usuarios.existsByCorreo("admin@test.cl")) {
            usuarios.save(new Usuario("Admin", "admin@test.cl", encoder.encode("Admin123!"), Rol.ADMIN));
            usuarios.save(new Usuario("Cliente", "cliente@test.cl", encoder.encode("Cliente123!"), Rol.CLIENTE));
        }
        if (productos.count() == 0) {
            Producto p = new Producto();
            p.setSlug("sauvage-dior");
            p.setNombre("Sauvage");
            p.setMarca("Dior");
            p.setCategoria("Masculinos");
            p.setPrecio(89990);
            p.setStock(10);
            p.setImagen("x.jpg");
            productos.save(p);
        }
    }

    private String login(String correo, String clave) throws Exception {
        String cuerpo = "{\"correo\":\"" + correo + "\",\"password\":\"" + clave + "\"}";
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return nodo.get("accessToken").asText();
    }

    private static final String PRODUCTO_NUEVO =
            "{\"nombre\":\"Nuevo\",\"marca\":\"Marca\",\"categoria\":\"Unisex\",\"precio\":50000,\"stock\":3,\"imagen\":\"i.jpg\"}";

    @Test
    void listarProductosEsPublico() throws Exception {
        mvc.perform(get("/api/productos")).andExpect(status().isOk()).andExpect(jsonPath("$.length()", greaterThan(0)));
    }

    @Test
    void crearProductoSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(PRODUCTO_NUEVO))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crearProductoComoClienteDevuelve403() throws Exception {
        String token = login("cliente@test.cl", "Cliente123!");
        mvc.perform(post("/api/productos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO_NUEVO))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeCrearYEliminarProducto() throws Exception {
        String token = login("admin@test.cl", "Admin123!");
        String creado = mvc.perform(post("/api/productos").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(PRODUCTO_NUEVO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.slug").value("nuevo-marca"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(creado).get("id").asLong();
        mvc.perform(delete("/api/productos/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"admin@test.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer token.falso.aqui"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshEntregaTokensNuevos() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"cliente@test.cl\",\"password\":\"Cliente123!\"}"))
                .andReturn().getResponse().getContentAsString();
        String refresh = json.readTree(respuesta).get("refreshToken").asText();
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refresh + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }

    @Test
    void refreshTokenNoSirveParaLlamarALaApi() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"cliente@test.cl\",\"password\":\"Cliente123!\"}"))
                .andReturn().getResponse().getContentAsString();
        String refresh = json.readTree(respuesta).get("refreshToken").asText();
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + refresh))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void soloAdminVeUsuarios() throws Exception {
        String cliente = login("cliente@test.cl", "Cliente123!");
        mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + cliente)).andExpect(status().isForbidden());
        String admin = login("admin@test.cl", "Admin123!");
        mvc.perform(get("/api/usuarios").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(greaterThan(1))));
    }
}
