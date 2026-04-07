
package com.minicafe.server.controller;

import com.minicafe.server.model.Usuario;
import com.minicafe.server.security.JwtUtils;
import com.minicafe.server.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.minicafe.server.dto.LoginResponse;
import com.minicafe.server.model.Rol;
import com.minicafe.server.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Controlador encargado de gestionar los procesos de auteticacion del sistema.
 * Proporciona los puntos de entrada (endpoints) para el inicio de sesion,
 * registro de nuevos usuarios y cierre de sesion.
 * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "Autenticación", description = "Endpoints para el acceso, registro y salida de usuarios")
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private JwtUtils jwtUtils;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Operation(
        summary = "Iniciar sesión", 
        description = "Verifica las credenciales y devuelve un token JWT junto con los datos del usuario."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Login exitoso", 
            content = { @Content(mediaType = "application/json", 
            schema = @Schema(implementation = LoginResponse.class)) }),
        @ApiResponse(responseCode = "401", description = "Nombre de usuario o contraseña incorrectos", 
            content = @Content)
    })
    /**
     * Procesa la peticion de inicio de sesion (login).
     * Verifica las credenciales y, si son correctas, genera un token JWT que sirve 
     * como identificador de sesion y define el rol del usuario.
     * @param datosLogin Objeto que contiene el nombre de usuario y contrasenya.
     * @return ResponseEntity con el token y datos del usuario, o un error 401 si falla.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario datosLogin) {
        Usuario user = usuarioService.login(datosLogin.getNombre(), datosLogin.getPassword());

        if (user != null) {
            String token = jwtUtils.generarToken(user.getNombre(), user.getRol().name());
            // Ahora usamos la clase que esta en el paquete DTO
            return ResponseEntity.ok(new LoginResponse(token, user.getNombre(), user.getRol().name()));
        } else {
            return ResponseEntity.status(401).body("Usuario o contrasenya incorrectos");
        }
    }

    @Operation(
        summary = "Registrar un nuevo usuario", 
        description = "Crea un nuevo usuario en el sistema con el rol 'USER' por defecto."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado con éxito"),
        @ApiResponse(responseCode = "400", description = "El nombre de usuario ya existe en el sistema")
    })
    /**
     * Registra un nuevo usuario en el sistema a traves del servicio correspondiente
     * @param usuario Objeto con la informacion del usuario a crear.
     * @return El objeto Usuario ya guardado en la base de datos.
     */
    @PostMapping("/register")
    public ResponseEntity<?> registrar(@RequestBody Usuario usuario) {
        // 1. Verificamos si el nombre ya está pillado
        if(usuarioRepository.existsByNombre(usuario.getNombre())){
            // Devolvemos 400 (que es un 4xxClientError)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Error: El nom d'usuari ja existeix");
        }       
        // 2. Si no existe, procedemos a guardar (tu código actual)
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        // 3. Forzamos a crear el usuario como USER
        usuario.setRol(Rol.USER);
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioGuardado);
    }

    /**
     * Proces a la peticion de final de sesion (logout).
     * En una arquitectura stateless (JWT), confirma la recepcion de la peticion
     * para que el cliente proceda a eliminar el token de su memoria local.
     * @return ResponseEntity con un mensaje confirmando el cierre de sesion.
     */
    @Operation(
        summary = "Cerrar sesión", 
        description = "Notifica al sistema el cierre de sesión. Al ser JWT (Stateless), el cliente debe borrar el token localmente."
    )
    @ApiResponse(responseCode = "200", description = "Confirmación de cierre de sesión")
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // En un sistema Stateless (JWT), el logout real lo hace el cliente
        // borrando el token de su memoria. 
        // Aquí simplemente confirmamos que la petición ha sido recibida.
        return ResponseEntity.ok("Sessió tancada correctament");
    }
    /**
     * Constructor por defecto
     */
    public AuthController(){}

}
