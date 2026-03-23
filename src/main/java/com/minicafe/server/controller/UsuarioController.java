package com.minicafe.server.controller;

import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.UsuarioRepository;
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
 * * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Obtiene la lista completa de usuarios registrados en el sistema.
     * @return ResponseEntity con la lista de usuarios y estado 200 OK.
     */
    @GetMapping
    public ResponseEntity<List<Usuario>> listarTodos() {
        return ResponseEntity.ok(usuarioRepository.findAll());
    }

    /**
     * Permite al administrador crear un nuevo usuario manualmente.
     * Verifica que el nombre de usuario no esté duplicado antes de persistir.
     *  @param nuevo Objeto Usuario con los datos del nuevo registro.
     * @return ResponseEntity con el usuario creado (201 Created) o error 400 si ya existe.
     */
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
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarUsuario(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        usuarioRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
