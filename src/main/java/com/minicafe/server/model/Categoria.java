/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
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
public class Categoria {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String nombre;
    
    /**
     * Relacion inversa: Una categoria puede estar assignada a muchos juegos.
     * Usa @JsonIgnore para evitar ciclos infinitos durante la serializacion.
     */
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Juego> juegos;
    
    /**
     * Constructor simplificado para crear categorias solo con el nombre.
     * @param nombre El nombre de la categoria
     */
    public Categoria(String nombre){
        this.nombre = nombre;
    }
    
}
