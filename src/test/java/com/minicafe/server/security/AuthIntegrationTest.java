/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.minicafe.server.model.Rol;
import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.UsuarioRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.transaction.annotation.Transactional;

/**
 * Suite de pruebas de integracion para el sistema de autenticacion y registro.
 * Esta clase valida el comportamiento de endpoints de seguridad,
 * assegurando que el cifrado de contrasenyas y la generacion de tokens JWT 
 * funcionan correctamente en diferentes escenarios (Happy path y Edge Cases).
 * @author Pablo
 * @version 1.0
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // <--- USO DE H2
@Transactional // <--- Limpia la BD después de cada test
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private  UsuarioRepository usuarioRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * Prueba el registro de un nuevo usuario desde 0 (Camino Feliz)
     * Verifica qye el servisor acepta los datos i devuelve el objeto creado.
     * @throws Exception si hay un error en la eticion MockMvc.
     */
    @Test
    @Order(1)
    @DisplayName("Registre OK - Escenari estàndard")
    void registroExitoso()throws Exception{
        
        Usuario u = new Usuario();
        u.setNombre("nuevo_usuario_" + System.currentTimeMillis());
        u.setPassword("password123");
        u.setRol(Rol.USER);

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(u)))
                .andExpect(status().isCreated()); // devuelve 201
    }
    
    /**
     * Caso limite: intenta registrar un usuario que ya existe en la base de datos.
     * Valida que la restriccion de 'unique' del campo 'nombre' funciona.
     * @throws Exception su hay un error en la peticion MockMvc.
     */
    @Test
    @Order(2)
    @DisplayName("Registre fallit - Usuari duplicat")
    void registroDuplicado()throws Exception{
        Usuario u = new Usuario();
        u.setNombre("admin_test");
        u.setPassword("admin123");
        
        // contruye objeto mock que contiene peticion post a ese endpoint,
        // mappea ese objeto conviertiendo los valores en strings
        // y espera del servidor un error
        mockMvc.perform(post("/auth/register") 
            .contentType(MediaType.APPLICATION_JSON) 
            .content(objectMapper.writeValueAsString(u)))
            .andExpect(status().is4xxClientError());
        
    }
    /**
     * Valida el proceso de login con las credenciales correctas.
     * Se espera que el servidor devuelva un objeto LoginResponse con un token JWT
     * @throws Exception si hay un error en la peticion MockMvc.
     */
    @Test
    @Order(3)
    @DisplayName("Login OK - Generació del token")
    void loginExitoso()throws Exception{
        Usuario u = new Usuario();
        u.setNombre("admin_test"); // creado por el Seeder
        u.setPassword("admin123");
        
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(u)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
    /**
     * Escenario de seguridad: Login con contrasenya incorrecta.
     * Verifica que el sistema deniega el acceso con un codigo 401 Unauthorized.
     * @throws Exception si hay un error en la peticion MockMvc.
     */
    @Test
    @Order(4)
    @DisplayName("Login fallit - Credencials errònies")
    void loginPassErronea()throws Exception{
        Usuario u = new Usuario();
        u.setNombre("admin_test");
        u.setPassword("wrong_pass");
        
        mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(u)))
            .andExpect(status().isUnauthorized());
    }
}
