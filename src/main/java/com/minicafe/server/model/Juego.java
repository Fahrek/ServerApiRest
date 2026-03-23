
package com.minicafe.server.model;

import jakarta.persistence.*;
import lombok.*;


/**
 * Entidad que representa un juego dentro del catalogo de la ludoteca.
 * Esta clase permite el almacenamiento permanente de la informacion de los juegos,
 * incluyendo datos de categoria, disponibilidad i la ruta de su imagen.
 * Se utilizan anotaciones de Lombok para la generacion automatica de metodos de acceso.
 * @author Pablo
 * @version 1.0
 */
@Data
@Entity
@Table(name = "juegos")
@NoArgsConstructor
@AllArgsConstructor
public class Juego {
    
    /** Identificador unico autoincremental del juego(Clave Primaria). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /** Nombre del juego; tienen que ser unico en el sistema para evitar duplicados. */
    @Column(nullable = false, unique = true)
    private String nombre;
       
    /** Descripcion o rango del numero de jugadores permitidos. */
    @Column(nullable = false, unique =false)
    private String numJugadores;
    
    /**
     * Relacion clave: muchos juegos pertenecen a una unica categoria.
     * @JoinColumn crea la columna categoria_id a la tabla de juegos como una Foreing Key
     */
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
    
    /** Estado de la disponibilidad del juego para ser usado o reservado. */
    @Column(nullable = false)
    private boolean disponible;
    
    /**
     * Breve descripcion del juego
     */
    @Column(nullable = true)
    private String descripcion;
    
    /** Ruta o nombre del fichero de la imagen del juego almacenado en el server. 
     * Este dato se enviara cuando se liste el catalogo de juegos. 
     */
    @Column(nullable = true)
    private String rutaImagen; // Aqui es donde guardaremos las fotos
    
    
}
