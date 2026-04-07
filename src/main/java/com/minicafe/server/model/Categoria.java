/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *Entidad que representa una categoria de juego(ej: tablero, cartas, rol).
 * Esta entidad permite agrupar los juegos i facilitar las busquedas filtradas.
 * @author Pablo
 */
@Entity
@Table(name="categorias")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Modelo que representa una categoria de juegos")
public class Categoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "ID de la categoria", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    @Schema(description = "Nombre de la categoria", example = "Estrategia")
    private String nombre;
    
    /**
     * Relacion inversa: Una categoria puede estar assignada a muchos juegos.
     * Usa @JsonIgnore para evitar ciclos infinitos durante la serializacion.
     */
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)
    @JsonIgnore
    @Schema(hidden = true)
    private List<Juego> juegos;
    
    /**
     * Constructor simplificado para crear categorias solo con el nombre.
     * @param nombre El nombre de la categoria
     */
    public Categoria(String nombre){
        this.nombre = nombre;
    }
    
}
