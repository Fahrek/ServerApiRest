/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.config;

import com.minicafe.server.model.Categoria;
import com.minicafe.server.model.Juego;
import com.minicafe.server.model.Mesa;
import com.minicafe.server.model.Rol;
import com.minicafe.server.model.Turno;
import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.CategoriaRepository;
import com.minicafe.server.repository.JuegoRepository;
import com.minicafe.server.repository.MesaRepository;
import com.minicafe.server.repository.TurnoRepository;
import com.minicafe.server.repository.UsuarioRepository;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Componente de configuración encargado de la inicialización de datos (Seeding) en la base de datos.
 * Se ejecuta automáticamente al arrancar la aplicación para garantizar que existan usuarios,
 * categorías y juegos base necesarios para el funcionamiento de los clientes.
 * @author Pablo
 * @version 1.0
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
    @Autowired
    private TurnoRepository turnoRepository;
    
    @Autowired
    private MesaRepository mesaRepository;
    
    /**
     * Constructor por defecto de DataSeeder.
     */
    public DataSeeder() {}

    /**
     * Método principal de ejecución que se activa al inicio de la aplicación Spring Boot.
     * Coordina el sembrado de categorías, usuarios y juegos dentro de una transacción.
     * @param args Argumentos de línea de comandos.
     */
    @Override
    @Transactional
    public void run(String... args) {
        
        System.out.println("Iniciando la carga de datos iniciales de la BD....");
        seedCategorias();
        seedUsuarios();
        seedTurnos();
        seedMesas();
        seedJuegos();
        
    }

    /**
     * Inserta las categorías predefinidas en el sistema si no existen previamente.
     * Las categorías base son: Estrategia, Familiar, Rol y Party.
     */
    private void seedCategorias() {
        List<String> nombres = Arrays.asList("Estrategia", "Familiar", "Rol", "Party");
        for (String nombre : nombres) {
            if (categoriaRepository.findByNombre(nombre).isEmpty()) {
                categoriaRepository.saveAndFlush(new Categoria(nombre));
                System.out.println(">> Categoria '" + nombre + "' creada.");
            }
        }
    }

    /**
     * Crea los usuarios de prueba con diferentes roles (ADMIN y USER)
     */
    private void seedUsuarios() {
        crearUsuarioSiNoExiste("admin_test", "admin123", Rol.ADMIN);
        crearUsuarioSiNoExiste("user_test", "user123", Rol.USER);
    }
    
    /**
     * Lógica auxiliar para crear un usuario solo si su nombre no está ya registrado.
     * Realiza el cifrado de la contraseña antes de persistir el objeto.
     * @param nombre El nombre de usuario (username).
     * @param pass La contraseña en texto plano (será cifrada con BCrypt).
     * @param rol El Enum Rol asignado (ej: "ADMIN", "USER").
     */
    private void crearUsuarioSiNoExiste(String nombre, String pass, Rol rol){
        if(!usuarioRepository.existsByNombre(nombre)){
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setPassword(passwordEncoder.encode(pass));
            u.setRol(rol);
            usuarioRepository.save(u);
            System.out.println(">> Usuario " + nombre + "'(" + rol + ") creado.");
        }
    }
    /**
    * Inicializa los turnos de la ludoiteca si la tabla esta vacía.
    * Define bloques de 2 hora con 30 min de margen para limpieza
    */
    private void seedTurnos(){
        
        if (turnoRepository.count() == 0) {
            crearTurno("MAÑANA 1", "09:30", "11:30");
            crearTurno("MAÑANA 2", "12:00", "14:00");
            crearTurno("TARDE 1", "15:30", "17:30");
            crearTurno("TARDE 2", "18:00", "20:00");
            System.out.println(">> Turnos iniciales creados.");
        }
    }
    private void crearTurno(String nombre, String inicio, String fin) {
        turnoRepository.save(new Turno(nombre, LocalTime.parse(inicio), LocalTime.parse(fin)));
    }
    private void seedMesas() {
        if (mesaRepository.count() == 0) {
            mesaRepository.save(new Mesa(1, 4)); // Nombre y capacidad
            mesaRepository.save(new Mesa(2, 4));
            mesaRepository.save(new Mesa(3, 2));
            mesaRepository.save(new Mesa(4, 8));
            System.out.println(">> Mesas iniciales creadas.");
        }
    }
    /**
     * Población inicial de juegos de mesa. Vincula los juegos a categorías existentes.
     * Si la categoría necesaria no existe, el proceso lanzará una excepción.
     * @throws RuntimeException si no se encuentra la categoría necesaria en la base de datos.
     */
    private void seedJuegos(){
        // Buscamos la categoría. Si no existe, lanzamos un aviso y no intentamos crear juegos.
        Categoria est = categoriaRepository.findByNombre("Estrategia").orElse(null);
        Categoria fam = categoriaRepository.findByNombre("Familiar").orElse(null);
        Categoria par = categoriaRepository.findByNombre("Party").orElse(null);

        if (est != null) {
            crearJuegoSiNoExiste("Catan", "3-4", est, "Colonización y comercio.", "catan.jpg");
            crearJuegoSiNoExiste("Terraforming Mars", "1-5", est, "Complejo y divertido.", "terraforming.jpg");
        }
        if (fam != null) {
            crearJuegoSiNoExiste("Carcassonne", "2-5", fam, "Construcción de paisajes medievales.", "carcassonne.jpg");
        }
        if (par != null) {
            crearJuegoSiNoExiste("Dixit", "3-6", par, "Juego de imaginación y cartas.", "dixit.jpg");
        }
        
    }
    
    
    /**
     * Lógica auxiliar para crear un juego solo si su nombre no existe en el repositorio.
     * Define el estado inicial del juego como 'Disponible'.
     * @param nombre Nombre identificativo del juego.
     * @param jugadores Rango o número de jugadores (ej: "2-4").
     * @param cat Objeto {@link Categoria} al que pertenece el juego.
     * @param descripcion Breve explicación de la temática del juego.
     */
    private void crearJuegoSiNoExiste(String nombre, String jugadores, Categoria cat, 
            String descripcion,String rutaImagen) {
        
        if (!juegoRepository.existsByNombre(nombre)) {
            Juego j = new Juego();
            j.setNombre(nombre);
            j.setNumJugadores(jugadores);
            j.setCategoria(cat);
            j.setDescripcion(descripcion);
            j.setDisponible(true);
            j.setRutaImagen(rutaImagen);
            juegoRepository.save(j);
            System.out.println(">> Juego '" + nombre + "' creado.");
        }
    }
    
}
