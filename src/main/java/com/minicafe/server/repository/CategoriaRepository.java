
package com.minicafe.server.repository;

import com.minicafe.server.model.Categoria;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author Pablo
 */
public interface CategoriaRepository extends JpaRepository<Categoria, Long>{
    
    /**
     * Buca una categoria por su nombre exacto
     * @param nombre Nombre de la categoria.
     * @return Un Optional con la categoria si la encuentra
     */
    Optional <Categoria> findByNombre(String nombre);
}
