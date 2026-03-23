/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.controller;

import com.minicafe.server.model.Categoria;
import com.minicafe.server.repository.CategoriaRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para gestionar las categorias de la ludoteca
 * Permitir mmantener el catalogo de tipos de juego disponibles.
 * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/categorias")
public class CategoriaController {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    /**
     * Crea una nueva categoría de juego.
     * Requiere permisos de administrador.
     * * @param nueva Objeto Categoria con los datos a persistir.
     * @return ResponseEntity con la categoría creada y estado 201 Created.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> guardarCategoria(@RequestBody Categoria nueva) {
        Categoria guardada = categoriaRepository.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }
    /**
     * Recupera todas las categorías registradas en el sistema.
     * * @return ResponseEntity con la lista de categorías y estado 200 OK.
     */
    @GetMapping
    public ResponseEntity<List<Categoria>> listarCategorias() {
        List<Categoria> categorias = categoriaRepository.findAll();
        return ResponseEntity.ok(categorias);
    }
    
    /**
     * Actualiza los datos de una categoría existente identificada por su ID.
     * Requiere permisos de administrador.
     * * @param id Identificador único de la categoría.
     * @param catActualizada Objeto con los nuevos datos.
     * @return ResponseEntity con la categoría actualizada (200 OK) o 404 Not Found si no existe.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizarCategoria(@PathVariable Long id, @RequestBody Categoria catActualizada) {
        return categoriaRepository.findById(id)
            .map(catExistente -> {
                catExistente.setNombre(catActualizada.getNombre());
                // Si el modelo incluyera descripción u otros campos, se actualizarían aquí
                Categoria salvada = categoriaRepository.save(catExistente);
                return ResponseEntity.ok(salvada);
            })
            .orElse(ResponseEntity.notFound().build());
    }
    /**
     * Elimina una categoría de forma permanente del sistema.
     * Requiere permisos de administrador.
     * * @param id Identificador de la categoría a eliminar.
     * @return ResponseEntity con estado 204 No Content si se elimina, o 404 Not Found si el ID es inválido.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> borrarCategoria(@PathVariable Long id) {
        if (!categoriaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        categoriaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
