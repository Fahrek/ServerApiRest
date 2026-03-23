/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import com.minicafe.server.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * Juago de pruebas para validar que se ofrecen las respuestas al cliente acordes
 * con el rol quetiene en la aplicacion
 * @author Pablo
 */
@SpringBootTest
@AutoConfigureMockMvc
public class UsuarioIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    
    // Metodo para obtener el token de ADMIN
    private String obtenerTokenAdmin() throws Exception {
        Usuario login = new Usuario();
        login.setNombre("admin_test");
        login.setPassword("admin123");
        String response = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        
        // EExtraer el token del JSON 
        return JsonPath.read( response, "$.token");
    }
    private String obtenerTokenUser() throws Exception {
        Usuario login = new Usuario();
        login.setNombre("user_test");
        login.setPassword("user123");
        String response = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(login)))
                .andReturn().getResponse().getContentAsString();
        
        // EExtraer el token del JSON 
        return JsonPath.read( response, "$.token");
    }
    
    @Test
    public void listarUsuariosComoAdmin_Succes() throws Exception{
        String token = obtenerTokenAdmin();
        
        mockMvc.perform(get("/usuarios")
        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
    @Test
    void listarUsuariosComoUser_Forbidden() throws Exception{
        
        String tokenUser = obtenerTokenUser();
        
        mockMvc.perform(get("/usuarios")
                .header("Authorization", "Bearer " + tokenUser))
                .andExpect(status().isForbidden()); // Esperamos un 403
    }
    @Test
    public void listarUsuariosSinToken_Unauthorized() throws Exception {
        mockMvc.perform(get("/usuarios"))
                .andExpect(status().isForbidden()); // Esperamos un 401
    }
}
