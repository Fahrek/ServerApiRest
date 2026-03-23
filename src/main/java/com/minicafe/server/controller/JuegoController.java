package com.minicafe.server.controller;

import com.minicafe.server.model.Juego;
import com.minicafe.server.repository.CategoriaRepository;
import com.minicafe.server.repository.JuegoRepository;
import com.minicafe.server.service.FileService;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
// Para las imagenes
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controlador REST para la gestion del catalogo de juegos de la ludoteca.
 * Proporciona los endpoints paa realizar operaciones CRUD, filtrar juegos por categoria o disponibilidad 
 * y gestionar la subida y visualizacion de imagenes.
 * @author Pablo
 * @version 1.0
 */
@RestController
@RequestMapping("/juegos")
public class JuegoController {
    
    /**
     * Constructor por defecto
     */
    public JuegoController(){}

    @Autowired
    private JuegoRepository juegoRepository;
    
    @Autowired
    private CategoriaRepository categoriaRepository;
    
    @GetMapping
    public ResponseEntity<List<Juego>> listarTodos() {
        return ResponseEntity.ok(juegoRepository.findAll());
    }
    /**
     * Crea un nuevo juego asociandolo a una categoria existente.
     * El JSON tiene que venir asi { "nombre": "...", "categoria": "{id": 1}, ...}
     * @param juego Recibe un @ResponseEntity objeto Juego en el cuerpo de la solicitud
     * @return Un ResposeEntity con un error badRequest que contiene texto o 
     * ResponseEntity que contiene una respuesta HTTP con estado 200 OK
     */
    @PostMapping
    public ResponseEntity<?> guardarJuego(@RequestBody Juego juego){
        // debe validar que la categoria enviada existe realmente en la BD
        if(juego.getCategoria() == null || juego.getCategoria().getId() == null){
            return ResponseEntity.badRequest().body("Error: el joc hade tenir una categoria con ID valido");
        }
        return categoriaRepository.findById(juego.getCategoria().getId())
                .<ResponseEntity<?>>map(categoria ->{
                    juego.setCategoria(categoria);
                    Juego guardado = juegoRepository.save(juego);
                        return ResponseEntity.ok(guardado);
                })
                .orElse(ResponseEntity.badRequest().body("Error: La categoria especificada no existeix"));           
    }
    /**
     * Filtra juegos por nombre de categoria.
     * @param nombre Recibe un @Pathvariable String nombre que se encuentra
     * en la solicitud.
     * @return Una Lista de objetos Juego
     */
    @GetMapping("/categoria/{nombre}")
    public List<Juego> listarPorCategoria(@PathVariable String nombre) {
        // Ara busquem a través de la relació
        return juegoRepository.findByCategoriaNombre(nombre);
    }

    /**
     * Recupera solo los juegos que estan marcados como disponibles.
     * @return Lista de juegos disponibles para la reserva.
     */
    @GetMapping("/disponibles")
    public List<Juego> listarDisponibles() {
        return juegoRepository.findByDisponibleTrue();
    }

    

    /**
     * Actualiza la informacion de un juego existente.
     * @param id El identificador del juego a modificar.
     * @param juegoActualizado El juego modificado
     * @return El juego actualizado o null si no existe.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> actualizarJuego(@PathVariable Long id, @RequestBody Juego juegoActualizado){
        return juegoRepository.findById(id)
                .<ResponseEntity<?>>map(juegoExistente ->{
                    //Actualizamos los campos
                    juegoExistente.setNombre(juegoActualizado.getNombre());
                    juegoExistente.setNumJugadores(juegoActualizado.getNumJugadores());
                    juegoExistente.setDisponible(juegoActualizado.isDisponible());
                    juegoExistente.setDescripcion(juegoActualizado.getDescripcion());
                    
                    //Verificamos si la categoria ha cambiado y existe
                    if (juegoActualizado.getCategoria() != null) {
                    return categoriaRepository.findById(juegoActualizado.getCategoria().getId())
                        .<ResponseEntity<?>>map(cat -> {
                            juegoExistente.setCategoria(cat);
                            return ResponseEntity.ok(juegoRepository.save(juegoExistente));
                        })
                        .orElse(ResponseEntity.badRequest().body("La categoría especificada no existe"));
                }
                
                return ResponseEntity.ok(juegoRepository.save(juegoExistente));
                })
        .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Elimina un juego del sistema a partir de su id.
     * @param id El id del juego a borrar.
     * @return Un ResponseEntity con el codigo HTTP
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarJuego(@PathVariable Long id){
        if(!juegoRepository.existsById(id)){
            return ResponseEntity.notFound().build();
        }
        juegoRepository.deleteById(id);
        return ResponseEntity.noContent().build(); // Devuelve codigo 204, estandard para borrado
    }
    
    
    
    @Autowired
    private FileService fileService; // Inyectamos nuestro nuevo servicio

    /**
     * Gestiona la subida de una imagen i la asocia a un juego especifico.
     * Llama al servicio de ficheros para guardar la imagen y generar la miniatura.
     * @param id El id del juego al cual pertenece la imagen.
     * @param archivo El fichero de imagen recibido.
     * @return El juego actualizado con la ruta de la imagen o null en caso de error.
     */
    @PostMapping("/{id}/subir-imagen")
    public Juego subirImagen(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo) {
        Juego juego = juegoRepository.findById(id).orElse(null);

        if (juego != null) {
            try {
                // Guardamos el archivo físicamente y obtenemos el nombre
                String nombreImagen = fileService.guardarArchivo(archivo);

                // Guardamos ese nombre en el campo String de la base de datos
                juego.setRutaImagen(nombreImagen);
                return juegoRepository.save(juego);

            } catch (IOException e) {
                e.printStackTrace(); // Para ver errores en la consola de NetBeans
                return null;
            }
        }
        return null;
    }

    /**
     * Sirve el recurso de la imagen para ser visualizada por los clientes.
     * Permite tanto la visualizacion de la imagen original como de la miniatura (thumb_).
     * @param nombreArchivo El nombre del fichero de la imagen almacenada.
     * @return  ResponseEntity con el recurso binario de la imagen.
     */
    @GetMapping("/imagen/{nombreArchivo:.+}")
    public ResponseEntity<Resource> verImagen(@PathVariable String nombreArchivo) {
        try {
            Path ruta = fileService.cargarArchivo(nombreArchivo);
            Resource recurso = new UrlResource(ruta.toUri());

            if (recurso.exists() || recurso.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE) // O PNG según tu app
                        .body(recurso);
            }
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.notFound().build();
    }
}
