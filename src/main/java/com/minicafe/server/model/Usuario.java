

package com.minicafe.server.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;

/**
 * Entidad que representa un usuario en el sistema.
 * Esta clase se encarga de mapear la informacion del usuario con la tabla
 * 'usuarios' de lqa base de datos, permitiendo el almacenamiento permanante de los datos.
 * @author Pablo
 * @version 1.0
 */
@Entity // Le dice a Spring: "Oye, crea una tabla en la BD para esto"
@Table(name = "usuarios") // Nombfe de la tabla en Postgres
public class Usuario {

    /** Identificador unico autoincremental del usuario (Clave Primaria).*/
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Se autoincrementa
    private Long id;
    
    /**Nombre del usuario para la auteticacion; Tiene que ser unico y no nulo.*/
    @Column(nullable = false, unique = true) // No puede ser nulo y no puede haber dos iguales
    private String nombre;
    
    /**Contrasenya cifrada del usurio.*/
    @Column(nullable = false)
    private String password;
    
    /**
     * Rol del usuario en el sistema (ej: 'ADMIN' o 'USER').
     * Determina el tipo de pantalla principal que vera el cliente.
     */
    private String rol; // Aqui guardaremos "ADMIN" o "USER"
    
    /**
     * Constructor necesario para la persistencia de datos con JPA.
     */
    public Usuario() {}

    /**
     * Obtiene el id del usuario
     * @return El identificador del usuario.
     */
    public Long getId() { return id; }
    
    /** 
     * Asigna el id del usuario
     * @param id Nuevo identificador del usuario.
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Obtiene el nombre del usuario.
     * @return El nombre del usuario.
     */
    public String getNombre() { return nombre; }
    
    /**
     * Asigna un nombre.
     * @param nombre Nuevo nombre del usuario.
     */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /**
     * Obtiene el password del usuario,
     * @return La contrasenya cifrada.
     */
    public String getPassword() { return password; }
    /**
     * Asigna un password.
     * @param password Nueva contrasenya, tiene que pasar por el servicio de cifrado.
     */
    public void setPassword(String password) { this.password = password; }

    /**
     * Obtiene el rol.
     * @return El rol del usuario.
     */
    public String getRol() { return rol; }
    /**
     * Asigna un rol al usuario.
     * @param rol El nuevo rol del usuario ('ADMIN' o 'USER').
     */
    public void setRol(String rol) { this.rol = rol; }
}
