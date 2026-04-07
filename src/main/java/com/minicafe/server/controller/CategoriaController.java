/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.minicafe.server.controller;

import com.minicafe.server.model.Categoria;
import com.minicafe.server.repository.CategoriaRepository;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST encargado de gestionar las categorías de la ludoteca.
 * Permite mantener el catálogo de tipos de juego disponibles (Estrategia, Rol, etc.)
 * proporcionando las operaciones CRUD básicas mediante puntos de acceso protegidos.
 * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/categorias")
@Tag(name = "Categorías", description = "Gestión del catálogo de categorías de juegos")
public class CategoriaController {
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    /**
     * Constructor por defecto de CategoriaController.
     */
    public CategoriaController() {}
    
    /**
     * Crea una nueva categoría de juego.
     * Requiere permisos de administrador.
     * @param nueva Objeto Categoria con los datos a persistir.
     * @return ResponseEntity con la categoría creada y estado 201 Created.
     */
    @Operation(summary = "Crear una categoría", description = "Añade una nueva categoría al catálogo. Requiere rol ADMIN.", security = @SecurityRequirement(name = "BearerAuth"))

    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Categoría creada correctamente"),
        @ApiResponse(responseCode = "400", description = "Error en los datos enviados o nombre duplicado")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categoria> guardarCategoria(@RequestBody Categoria nueva) {
        Categoria guardada = categoriaRepository.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }
    /**
     * Recupera todas las categorías registradas en el sistema.
     * @return {@link ResponseEntity} con la lista de categorías y estado 200 OK.
     */
    @Operation(summary = "Listar todas las categorías", description = "Retorna el listado completo de categorías existentes.")
    @ApiResponse(responseCode = "200", description = "Lista de categorías obtenida con éxito")
    @GetMapping
    public ResponseEntity<List<Categoria>> listarCategorias() {
        List<Categoria> categorias = categoriaRepository.findAll();
        return ResponseEntity.ok(categorias);
    }
    
    /**
     * Actualiza los datos de una categoría existente identificada por su ID.
     * Requiere permisos de administrador.
     * @param id Identificador único de la categoría.
     * @param catActualizada Objeto con los nuevos datos.
     * @return {@link ResponseEntity} con la categoría actualizada (200 OK) o 404 Not Found si no existe.
     */
    @Operation(summary = "Actualizar categoría", description = "Modifica los datos de una categoría existente por su ID. Requiere rol ADMIN.", security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Categoría actualizada"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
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
     * @param id Identificador de la categoría a eliminar.
     * @return {@link ResponseEntity} con estado 204 No Content si se elimina, o 404 Not Found si el ID es inválido.
     */
    @Operation(summary = "Eliminar categoría", description = "Borra una categoría permanentemente. Requiere rol ADMIN.", security = @SecurityRequirement(name = "BearerAuth"))
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Categoría eliminada"),
        @ApiResponse(responseCode = "404", description = "Categoría no encontrada")
    })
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
