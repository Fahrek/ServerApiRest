

package com.minicafe.server.repository;

import com.minicafe.server.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Interficie de repositorio para la entidad {@link Usuario}.
 * Extiende de {@link JpaRepository} para proporcionar operaciones CRUD basicas
 * y metofdos de consulta personalizados sobra la tabla de usuarios.
 * @author Pablo
 * @version 1.0
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long>{

    /**
     * Busca un usuario en la base de datos a partir de su nombre de usuario.
     * Este metodo es fundamental para el proceso de autenticacion, permitiendo 
     * recuperar el perfil i la contrasenyha cifrada para su validacion.
     * @param nombre El nombre del usurio a buscar.
     * @return Un {@link Optional} que contiene el usuario si se encuentra, o vacio en caso contrario.
     */
    Optional<Usuario> findByNombre(String nombre);
    
    /**
     * Verifica si un nombre de usuario ya está registrado en el sistema.
     * @param nombre El nombre de usuario a comprobar.
     * @return true si el nombre ya está en uso.
     */
    boolean existsByNombre(String nombre);
}
