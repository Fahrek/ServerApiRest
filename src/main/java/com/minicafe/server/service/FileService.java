
package com.minicafe.server.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import javax.imageio.ImageIO;

/**
 * Servicio encargado de la gestion de ficheros en el servidor.
 * Proporciona funcionalidades para el almacenamiento permanente de imagenes,
 * la generacion de nombres unicos para evitar conflictos y la creacion de miniaturas
 * para optimizar la carga en los clientes.
 * @author Pablo
 * @version 1.0
 */
@Service
public class FileService {
    
    //** Ruta relativa donde se almacenan las imagenes subidas. */
    private final String carpeta = "uploads";
    
    /**
     * Guarda un fichero multimedia en el disco duro del servidor.
     * Crea el directorio si no existe, genera un identificador unico (UUID)
     * @param archivo El fichero recibido a traves de la peticion HTTP.
     * @return El nombre unico del fichero guardado para su persistencia en la BD.
     * @throws IOException Si ocurre un error durante la escritura del fichero.
     */
    public String guardarArchivo(MultipartFile archivo) throws IOException{
        
        // 1. Si la carpeta no existe, la creamos
        Path directorio = Paths.get(carpeta);
        if(!Files.exists(directorio)){
            Files.createDirectories(directorio);            
        }
        // 2. Generamos un nombre unico para que no haya conflictos
        // Ejemplo:"foto.jpg" -> "a1b2-c3d4_foto.jpg"
        String nombreUnico = UUID.randomUUID().toString() + "-" + archivo.getOriginalFilename();
        // 3. Ruta completa del archivo
        Path rutaDestino = directorio.resolve(nombreUnico);
        // 4. Copiamos el archivo al disco duro
        Files.copy(archivo.getInputStream(), rutaDestino, StandardCopyOption.REPLACE_EXISTING);
        
        // Creamos la miniatura basándonos en la que acabamos de guardar
        crearMiniatura(rutaDestino);
        
        return nombreUnico; // Devolvemos el nombre para guardarlo en la DB
    }
    /**
     * Resuelve la ruta fisica de un fichero a partir de su nombre.
     * @param nombreArchivo El nombre del fichero almacenado.
     * @return El objeto {@link Path} que apunta a la ubicacion del fichero.
     */
    public Path cargarArchivo(String nombreArchivo) {
        return Paths.get(carpeta).resolve(nombreArchivo);
    }
    // Si los clientes quieren las imgenes en miniatura, ellos pediran algo asi
    // URL_BASE + "/juegos/imagen/thumb_" + juego.getRutaImagen()
    // Si el usuario hace clic en el juego para verlo en grande, ellos pedirán:
    // URL_BASE + "/juegos/imagen/" + juego.getRutaImagen()
    /**
     * Genera una miniatura (thumbnail) de una imagen original.
     * Redimensiona la imagen a 150x150 pixeles aplicando interpolacion bilinear
     * para mantener la calidad visual.
     * @param rutaOriginal La ruta del fichero original a procesar.
     * @throws IOException Si no se puede leer el original o escribir la miniatura.
     */
    private void crearMiniatura(Path rutaOriginal) throws IOException{
        
        // 1. Cargamos la imagen original desde el disco
        BufferedImage imgOriginal = ImageIO.read(rutaOriginal.toFile());
        
        // 2. Definimos el tamaño que queremos que tenga la miniatura
        int ancho = 150;
        int alto = 150;
        
        // 3. Creamos un lienzo vacio con las nuevas medidas
        BufferedImage miniatura = new BufferedImage(alto, ancho, BufferedImage.TYPE_INT_RGB);
        
        // 4. Usamos un picel (Graphics 2D) para dibujar la original en el lienzo pequeño
        Graphics2D g = miniatura.createGraphics();
        
        // TRUCO DE CALIDAD: Configuramos para que no se vea borrosa
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        
        // Dibujamos: (imagen, x, y, alto, observador)
        g.drawImage(imgOriginal, 0, 0, ancho, alto, null);
        g.dispose(); // Soltamos el pincel
        
        // 5. Guardamos la miniatura con el prefijo "thumb_" en la misma carpeta
        String nombreThumb = "thumb_" + rutaOriginal.getFileName().toString();
        Path rutaThumb = rutaOriginal.getParent().resolve(nombreThumb);
        
        ImageIO.write(miniatura, "jpg", rutaThumb.toFile());
        
    }
    /**
     * Constructor por defecto
     */
    public FileService(){}
}
