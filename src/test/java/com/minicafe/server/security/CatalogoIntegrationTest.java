/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minicafe.server.model.Categoria;
import com.minicafe.server.model.Juego;
import com.minicafe.server.repository.CategoriaRepository;
import com.minicafe.server.repository.JuegoRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
import org.springframework.test.context.ActiveProfiles;

/**
 *Pruebas de integracion para sistema de catalogo (Jugos i categoria)
 * Cada test hace rollback en la BD automaticamente
 * @author Pablo
 * @version 1.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // <--- USA H2
@Transactional
@DisplayName("Tests d'integarció: Cataleg de jocs i categories")
public class CatalogoIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Autowired
    private JuegoRepository juegoRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private Categoria catExistente;
    
    /**
     * Configuracion previa a cada ejecucion de los test
     * Recupera una categoria creada por el DataSeed para usarla en las pruebas
     */
    @BeforeEach
    public void setup(){
        // Buscamos la categoria 'Estrategia' que crea el DataSeeder
        catExistente = categoriaRepository.findByNombre("Estrategia")
                .orElseGet(()-> categoriaRepository.save(new Categoria("Estrategia")));
    }
    /**
     * Verifica que un usuario con un rol ADMIN puede crear un juego correctamente.
     * Valida la persistencia y la relacion ManyToOne con Categoria.
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Escenari: ADMIN crea un joc amb categoria vàlida")
    void crearJuegoAdminSuccess()throws Exception{
        Juego nuevoJuego = new Juego();
        nuevoJuego.setNombre("Juego de Prueba Unico");
        nuevoJuego.setCategoria(catExistente);
        nuevoJuego.setNumJugadores("2-4");
        nuevoJuego.setDisponible(true);
        
        mockMvc.perform(post("/juegos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(nuevoJuego)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Juego de Prueba Unico"));
    }
    /**
     * Prueba de seguridad: Un usuario con rol USER no tiene permisos de creación.
     * Se espera que el servidor devuelva un 403 Forbidden.
     */
    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Escenari: USER intenta crear un joc i rep 403")
    void crearJuegoUserForbidden() throws Exception{
        Juego j = new Juego();
        j.setNombre("Joc prohibit");
        j.setCategoria(catExistente);
        j.setNumJugadores("1-4");
        
        mockMvc.perform(post("/juegos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(j)))
                .andExpect(status().isForbidden());
    }
    
    /**
     * Caso Limite: Intenta asignar una categoria que no existe en la base de datos.
     * Verifica la gestion de errores del JuegoController(.orElse).
     */
    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Escenari: Intentar crear joc amb categoria ID inexistent")
    void crearJuegoCategoriaInexistente() throws Exception {
        Categoria catFalsa = new Categoria();
        catFalsa.setId(9999L);
        
        Juego j = new Juego();
        j.setNombre("Joc fantasma");
        j.setCategoria(catFalsa);
        j.setNumJugadores("1");
        
        mockMvc.perform(post("/juegos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(j)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("Error: el juego debe tener un nombre de categoria valida")));
    }
    
    /**
     * Verifica que el filtrado de juegos por categoria funciona
     */
    @Test
    @WithMockUser(roles = "USER")
    @DisplayName("Escenari: Llistar jocs per nom de categoria")
    void listarJuegosPorCategoria() throws Exception{
        Juego j1 = new Juego();
        j1.setNombre("Joc A");
        j1.setCategoria(catExistente);
        j1.setNumJugadores("2-6");
        juegoRepository.save(j1);
        
        mockMvc.perform(get("/juegos/categoria/Estrategia"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }
    
    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Escenari: ADMIN actualitza un joc existent")
    void actualizarJuegoAdminSuccess() throws Exception {
        // 1. Creamos un juego primero
        Juego original = new Juego();
        original.setNombre("Viejo Nombre");
        original.setNumJugadores("1");
        original.setDisponible(true);
        original.setCategoria(catExistente);
        original = juegoRepository.save(original);

        // 2. Modificamos el nombre
        original.setNombre("Nombre Actualizado");

        mockMvc.perform(put("/juegos/" + original.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(original)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Nombre Actualizado"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("Escenari: ADMIN elimina un joc")
    void eliminarJuegoAdminSuccess() throws Exception {
        // 1. Creamos un juego para borrarlo
        Juego aBorrar = new Juego();
        aBorrar.setNombre("A Borrar");
        aBorrar.setNumJugadores("1");
        aBorrar.setDisponible(true);
        aBorrar.setCategoria(catExistente);
        aBorrar = juegoRepository.save(aBorrar);

        // 2. Ejecutamos el delete
        mockMvc.perform(delete("/juegos/" + aBorrar.getId()))
                .andExpect(status().isNoContent());

        // 3. Verificamos que no existe
        Assertions.assertFalse(juegoRepository.existsById(aBorrar.getId()));
    }
}
