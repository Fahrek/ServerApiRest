
package com.minicafe.server.model;

import jakarta.persistence.*;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;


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
@Schema(description = "Modelo que representa un juego del catálogo")
public class Juego {
    
    /** Identificador unico autoincremental del juego(Clave Primaria). */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador único", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    
    /** Nombre del juego; tienen que ser unico en el sistema para evitar duplicados. */
    @Column(nullable = false, unique = true)
    @Schema(description = "Nombre del juego", example = "Catan")
    private String nombre;
       
    /** Descripcion o rango del numero de jugadores permitidos. */
    @Column(nullable = false, unique =false)
    @Schema(description = "Numero recomendado de jugadores", example = "2-4")
    private String numJugadores;
    
    /**
     * Relacion clave: muchos juegos pertenecen a una unica categoria.
     * @JoinColumn crea la columna categoria_id a la tabla de juegos como una Foreing Key
     */
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    @Schema(description = "Categoria a la que pertenece el juego")
    private Categoria categoria;
    
    /** Estado de la disponibilidad del juego para ser usado o reservado. */
    @Column(nullable = false)
    @Schema(description = "Estado de la disponibilidad para su reserva", example = "true")
    private boolean disponible;
    
    /**
     * Breve descripcion del juego
     */
    @Column(nullable = true)
    @Schema(description = "Breve comentario sobre el juego", example = "Juego de estrategia ambientado en la Edad Media")
    private String descripcion;
    
    /** Ruta o nombre del fichero de la imagen del juego almacenado en el server. 
     * Este dato se enviara cuando se liste el catalogo de juegos. 
     */
    @Column(nullable = true)
    @Schema(description = "Nombre del archivo de imagen en el servidor", accessMode = Schema.AccessMode.READ_ONLY)
    private String rutaImagen; // Aqui es donde guardaremos las fotos
    
    
}
