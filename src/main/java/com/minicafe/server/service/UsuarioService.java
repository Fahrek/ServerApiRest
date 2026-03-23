/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.minicafe.server.service;

import com.minicafe.server.model.Usuario;
import com.minicafe.server.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servcicio encargado de la logica de negocio relacionada con los usuarios.
 * Gestiona procesos criticos como el cifrado de contrasenyas durante el registro
 * y la validacion de credenciales en el proceso de login.
 * @author Pablo
 * @version 1.0
 */
@Service
public class UsuarioService {
    
    /**
     * Constructor por defecto
     */
    public UsuarioService(){}

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registra un nuevo usuario en el sistema realizando el cifrado de su contrasenya.
     * Este metodo asegura que la informacion sensible no se guarda en texto plano.
     * @param usuario El objeto usurio con los datos pproporcionados por el cliente.
     * @return El usuario ya guardado en la BD con la contrasenya ya cifrada
     */
    public Usuario registrarUsuario(Usuario usuario) {
        // Ciframos la contraseña antes de guardarla
        String passwordCifrada = passwordEncoder.encode(usuario.getPassword());
        usuario.setPassword(passwordCifrada);
        
        // Guardamos el usuario en la base de datos
        return usuarioRepository.save(usuario);
    }
    
    /**
     * Valida las credenciales de un usurio para permitir el acceso al sistema.
     * Cerca el usuario por su nombre i compara la contrasenya proporcionada con
     * la cifrada.
     * @param nombre Nombre del usuario que intenta acceder.
     * @param passwordPlana Contrasenya en texto plano enviada por el cliente.
     * @return El objeto {@link Usuario} si los datos son correctos; null en el caso contrario.
     */
    public Usuario login(String nombre, String passwordPlana){
        // Buscamos al usuario por nombre en la base de datos
        return usuarioRepository.findByNombre(nombre)
                // filter comprueba si la clave que envian coincide con la de BD
                .filter(user -> passwordEncoder.matches(passwordPlana, user.getPassword()))
                // Si no coincide o no existe, devuelve null
                .orElse(null);
                 
    }
}
