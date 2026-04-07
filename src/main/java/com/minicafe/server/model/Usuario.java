

package com.minicafe.server.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;


/**
 * Entidad que representa un usuario en el sistema.
 * Esta clase se encarga de mapear la informacion del usuario con la tabla
 * 'usuarios' de lqa base de datos, permitiendo el almacenamiento permanante de los datos.
 * @author Pablo
 * @version 1.0
 */
@Data
@Entity // Le dice a Spring: "Oye, crea una tabla en la BD para esto"
@Table(name = "usuarios") // Nombfe de la tabla en Postgres
@Schema(description = "Modelo que representa a un usuario del sistema")
public class Usuario {

    /** Identificador unico autoincremental del usuario (Clave Primaria).*/
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Se autoincrementa
    @Schema(description = "ID único autogenerado")
    private Long id;
    
    /**Nombre del usuario para la auteticacion; Tiene que ser unico y no nulo.*/
    @Column(nullable = false, unique = true) // No puede ser nulo y no puede haber dos iguales
    @Schema(description = "Nombre de acceso único", example = "pablo_admin")
    private String nombre;
    
    /**Contrasenya cifrada del usurio.*/
    @Column(nullable = false)
    @Schema(description = "Contraseña (se guarda cifrada en BD)", example = "123456")
    private String password;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Schema(description = "Rol del usuario", example = "ADMIN")
    private Rol rol;
    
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
    public Rol getRol() { return rol; }
    /**
     * Asigna un rol al usuario.
     * @param rol El nuevo rol del usuario ('ADMIN' o 'USER').
     */
    public void setRol(Rol rol) { this.rol = rol; }
}
