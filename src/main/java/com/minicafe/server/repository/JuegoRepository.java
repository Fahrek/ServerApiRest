
package com.minicafe.server.repository;

import com.minicafe.server.model.Juego;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *Interfaz de repositorio para la entidad {@link Juego}.
 * Proporciona los metodos necesarios para interactuar con la base de datos,
 * permitiendo el almacenamiento y recuperacion permanente de los juegos del sistema.
 * @author Pablo
 * @version 1.0
 */
public interface JuegoRepository extends JpaRepository<Juego, Long>{
    
    /**
     * Busca un juego especifico por su nombre exacto.
     * @param nombre Nombre del juego a buscar.
     * @return Un {@link Optional} con el juego encontrado o vacio si no existe.
     */
    Optional<Juego> findByNombre(String nombre);
    /*
    // Variante: Buscar juegos que contengan una palabra (para buscadores)
    List<Juego> findByNombreContainingIgnoreCase(String nombre);
    */
    /**
     * Comprueba si existe un juego con ese nombre
     * @param nombre
     * @return 
     */
    boolean existsByNombre(String nombre);
    /**
     * Recupera todos los juegos que se encuentran actualmente disponibles en el catalogo.
     * @return Una lista con los juegps donde el el atributo isDisponible es true.
     */
    List<Juego> findByDisponibleTrue();
    /*
    // Variante: Buscar por número de jugadores
    List<Juego> findByNumJugadores(String numJugadores);
    */
    
    /**
     * Recupera todos los juegos que forman parte de la categoria indicada.
     * @return Una lista con los juegps de una categoria en concreto.
     */
    List<Juego> findByCategoriaNombre(String nombre);
    
    
}
