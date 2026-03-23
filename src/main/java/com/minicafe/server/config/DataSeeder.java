/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.config;

import com.minicafe.server.model.Categoria;
import com.minicafe.server.model.Juego;
import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.CategoriaRepository;
import com.minicafe.server.repository.JuegoRepository;
import com.minicafe.server.repository.UsuarioRepository;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Com ponente que se ejecuta alinicar la aplicacion. Agrega un usuario admin y
 * un user, tambien una lista de categorias a la BD para que los clientes puedan
 * ya trabajar en sus entornos
 *
 * @author Pablo
 */
@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private CategoriaRepository categoriaRepository;
    @Autowired
    private JuegoRepository juegoRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedCategorias();
        seedUsuarios();
        seedJuegos();
    }

    private void seedCategorias() {
        List<String> nombres = Arrays.asList("Estrategia", "Familiar", "Rol", "Party");
        for (String nombre : nombres) {
            if (categoriaRepository.findByNombre(nombre).isEmpty()) {
                categoriaRepository.saveAndFlush(new Categoria(nombre));
                System.out.println(">> DataSeeder: Categoria '" + nombre + "' creada.");
            }
        }
    }

    private void seedUsuarios() {
        crearUsuarioSiNoExiste("admin_test", "admin123", "ADMIN");
        crearUsuarioSiNoExiste("user_test", "user123", "USER");
    }
    
    private void seedJuegos(){
        // Buscamos la categoría. Si no existe, lanzamos un aviso y no intentamos crear juegos.
        Categoria catEstrategia = categoriaRepository.findByNombre("Estrategia")
                .orElseThrow(() -> new RuntimeException("Error critico: No se encontro la categoria Estrategia"));
            // Existe la categoria Estrategia
            crearJuegoSiNoExiste("Catan", "3-4", catEstrategia, "El clásico de colonización.");
            crearJuegoSiNoExiste("Terraforming Mars", "1-5", catEstrategia, "Divertido y complejo"); // Descripción opcional
        
    }
    
    private void crearUsuarioSiNoExiste(String nombre, String pass, String rol){
        if(!usuarioRepository.existsByNombre(nombre)){
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setPassword(passwordEncoder.encode(pass));
            u.setRol(rol);
            usuarioRepository.save(u);
            System.out.println(">> Seeder: Usuario " + nombre + " creado.");
        }
    }
    
    
    private void crearJuegoSiNoExiste(String nombre, String jugadores, Categoria cat, String descripcion) {
        if (!juegoRepository.existsByNombre(nombre)) {
            Juego j = new Juego();
            j.setNombre(nombre);
            j.setNumJugadores(jugadores);
            j.setCategoria(cat);
            j.setDescripcion(descripcion);
            j.setDisponible(true);
            juegoRepository.save(j);
            System.out.println(">> DataSeeder: Juego '" + nombre + "' creado.");
        }
    }
}
