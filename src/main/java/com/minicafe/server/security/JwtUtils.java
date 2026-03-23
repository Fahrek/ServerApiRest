
package com.minicafe.server.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

/**
 * Clase de utilidad para la gestion de JSON Web Tokens (JWT).
 * Proporciona metodos para la generacion, validacion y extraccion de informacion
 * de los tokens de acceso, permitiendo un enfoque de seguridad 'stateless' en el servidor.
 * @author Pablo
 * @version 1.0
 */

@Component
public class JwtUtils {
    
    /**
     * Constructor por defecto
     */
    public JwtUtils(){}
    
    // 1. Leemos la clave secreta que hemos puesto en el application.properties
    @Value("${jwt.secret}")
    private String secretKey;
    
    // 2. Tiempo de vida del token (ej: 24 horas en milisegundos)
    /** Tiempo de expiracion del token: 24 horas expresadas en milisegundos. */
    private final long jwtExpirationMs = 86400000;
    
    // ----FUNCION A: GENERAR EL TOKEN ----
    /**
     * Genera un token JWT firmado que contiene la identidad del usuario y su rol.
     * @param nombreUsuario El nombre del usuario.
     * @param rol El rango de permisos asignado (ej: ADMIN, USER)
     * @return Un String que representa el token JWT compacto.
     */
    public String generarToken(String nombreUsuario, String rol){
        return Jwts.builder()
                .setSubject(nombreUsuario) // Nombre de la persona
                // Añadimos el rol como una "reclamacion" (Claim)
                .claim("rol", rol)
                .setIssuedAt(new Date()) // Fecha de creacion (hoy)
                .setExpiration(new Date((new Date().getTime() + jwtExpirationMs))) // Fecha de caducidad
                .signWith(getSignatureKey(), SignatureAlgorithm.HS256) // Firma digital
                .compact(); // Cerramos el pasaporte
    }
    
    // --- FUNCIÓN B: VER DE QUIÉN ES EL TOKEN ---
    /**
     * Extrae el nombre de usuario(Subjet) contenido en el cuerpo del token.
     * @param token El token JWT enviado por el cliente.
     * @return El nombre de usurio extraido.
     * @throws JwtException Si ocurre un error al procesar el token.
     */
    public String getNombreUsuarioDeToken(String token) {
        return Jwts.parserBuilder() // 1. Preparamos el "abre-sobres"
                .setSigningKey(getSignatureKey()) // 2. Cogemos la llave maestra para poder abrirlo
                .build()
                .parseClaimsJws(token) // 3. Procesamos el token
                .getBody() // 4. Entramos en la parte B (el contenido)
                .getSubject(); // 5. Sacamos el nombre (el dueño)
    }
    
    // --- FUNCION C: METODO PARA OBTENER EL ROL DESPUES
    /**
     * Extrae el rol o rango de permisos almacenado como una reclamacion (claim) en el token.
     * @param token El token JWT enviado por el cliente.
     * @return El rol del usuario como una cadena de texto.
     */
    public String getRolDeToken(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSignatureKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .get("rol", String.class);
    }

    // --- FUNCIÓN D: COMPROBAR SI EL PASAPORTE ES FALSO ---
    /**
     * Verifica si un token es autentico, ha sido firmado por este servidor y no ha caducado.
     * @param token El token JWT a validar
     * @return true si el token es valido y seguro; false en caso contrario.
     */
    public boolean validarToken(String token) {
        try {
            // Intentamos procesar el token con nuestra llave secreta
            Jwts.parserBuilder()
                    .setSigningKey(getSignatureKey())
                    .build()
                    .parseClaimsJws(token);
            return true; // Si llegamos aquí, todo es perfecto
        } catch (Exception e) {
            // Si la firma no coincide o ha caducado, saltará aquí
            return false;
        }
    }
      
    // --- FUNCIÓN E: CONVERTIR TU TEXTO SECRETO EN UNA LLAVE REAL ---
    /**
     * Genera una clave criptografica a partir del texto definido en la configuracion.
     * @return Un objeto {@link Key} utilizado para firmar y verificar tokens.
     */
    private Key getSignatureKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }
}
