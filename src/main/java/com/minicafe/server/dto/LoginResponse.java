
package com.minicafe.server.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * Objeto de Transferencia de Datos (DTO) utilizado para enviar la respuesta de login al cliente.
 * Este objeto empaqueta el identificador de sesion (token) y la informacion basica 
 * para que el cliente pueda gestionar el acceso i la interfaz segun el rol.
 * @author Pablo
 * @version 1.0
 */
@Getter
@Setter
public class LoginResponse {
    
    /**El token JWT que sirve como identificador se sesion 'stateless'.*/
    private String token;
    
    /**El nombre del usuario que ha iniciado la sesion.*/
    private String nombre;
    
    /**El rol del usuario (ej: 'ADMIN' o 'USER') que determinan la pantalla principal*/
    private String rol;
    
    /**
     * Constructor para inicializar la respuesta completa de login.
     * @param token El identificador generado por el servidor.
     * @param nombre El nombre del usuario autenticado.
     * @param rol El rango o permisos del usurio.
     */
    public LoginResponse(String token, String nombre,String rol){
        this.token = token;
        this.nombre = nombre;
        this.rol = rol;
    }
}
