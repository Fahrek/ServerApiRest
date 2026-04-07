package com.minicafe.server.controller;

import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para la gestión administrativa de usuarios.
 * Todas las operaciones de este controlador están restringidas exclusivamente 
 * a usuarios con el rol 'ADMIN'.
 * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Usuarios", description = "Gestión administrativa de usuarios (Requiere rol ADMIN)")
public class UsuarioController {
    
    /**
     * Constructor por defecto del controlador de usuarios.
     */
    public UsuarioController() {
    }

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Obtiene la lista completa de usuarios registrados en el sistema.
     * @return ResponseEntity con la lista de usuarios y estado 200 OK.
     */
    @Operation(summary = "Listar todos los usuarios", description = "Obtiene una lista de todos los usuarios registrados. Solo accesible por administradores.",
            security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista obtenida correctamente"),
        @ApiResponse(responseCode = "403", description = "Acceso denegado (No eres ADMIN)")
    })
    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    /**
     * Permite al administrador crear un nuevo usuario manualmente.
     * Verifica que el nombre de usuario no esté duplicado antes de persistir.
     * @param nuevo Objeto Usuario con los datos del nuevo registro.
     * @return ResponseEntity con el usuario creado (201 Created) o error 400 si ya existe.
     */
    @Operation(summary = "Crear un nuevo usuario", description = "Registra un usuario manualmente. Se encarga de cifrar la contraseña antes de guardar.",
            security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado con éxito"),
        @ApiResponse(responseCode = "400", description = "El nombre de usuario ya existe")
    })
    @PostMapping
    public ResponseEntity<?> crearUsuario(@RequestBody Usuario nuevo) {
        if (usuarioRepository.existsByNombre(nuevo.getNombre())) {
            return ResponseEntity.badRequest().body("Error: El nombre de usuario ya existe.");
        }
        
        // Ciframos la contraseña antes de guardar
        nuevo.setPassword(passwordEncoder.encode(nuevo.getPassword()));
        Usuario guardado = usuarioRepository.save(nuevo);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    /**
     * Actualiza los datos de un usuario existente (nombre, rol o contraseña).
     * @param id Identificador único del usuario a modificar.
     * @param datosActualizados Objeto con los nuevos valores.
     * @return ResponseEntity con el usuario modificado o 404 Not Found si no existe.
     */
    @Operation(summary = "Actualizar un usuario", description = "Modifica los datos de un usuario existente. Si se envía contraseña, esta se vuelve a cifrar.",
            security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario actualizado correctamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarUsuario(@PathVariable Long id, @RequestBody Usuario datosActualizados) {
        return usuarioRepository.findById(id)
            .map(usuarioExistente -> {
                usuarioExistente.setNombre(datosActualizados.getNombre());
                usuarioExistente.setRol(datosActualizados.getRol());
                
                // Si el admin envía una nueva contraseña, la ciframos
                if (datosActualizados.getPassword() != null && !datosActualizados.getPassword().isEmpty()) {
                    usuarioExistente.setPassword(passwordEncoder.encode(datosActualizados.getPassword()));
                }
                
                Usuario salvado = usuarioRepository.save(usuarioExistente);
                return ResponseEntity.ok(salvado);
            })
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Elimina a un usuario del sistema de forma permanente.
     * @param id Identificador del usuario a eliminar.
     * @return ResponseEntity con estado 204 No Content si se borra, o 404 si no existe.
     */
    @Operation(summary = "Eliminar un usuario", description = "Borra permanentemente un usuario por su ID.",security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario eliminado correctamente"),
        @ApiResponse(responseCode = "404", description = "ID de usuario no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
