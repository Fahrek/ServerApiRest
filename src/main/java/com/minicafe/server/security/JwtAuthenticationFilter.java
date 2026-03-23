
package com.minicafe.server.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.util.Collections;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


/**
 * Filtro de autenticacion que intercepta cada peticion HTTP para validar la presencia
 * de un token JWT en la cabecera 'Authorization'.
 * Esta clase extiende de {@link OncePerRequestFilter} para asegirar una unica ejecucion
 * por cada peticion enviada al servidor.
 * @author Pablo
 * @version 1.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
    
    /**
     * Constructor por defecto
     */
    public JwtAuthenticationFilter(){}
    
    @Autowired
    private JwtUtils jwtUtils; // La maquina que sabe leer tokens
    
    /**
     * Metodo principal del filtro que realiza la logica de extraccion y validacion del token.
     * Si el token es valido, se establece la auteticacion en el contexto de seguridad de Spring.
     * @param request El objeto que contiene la peticion del cliente.
     * @param response El objeto para gestionar la respuesta del servidor.
     * @param filterChain La cadena de filtros que permite continuar con el procesamiento.
     * @throws ServletException Si ocurre un error interno en el procesamiento de la peticion.
     * @throws IOException Si ocurre un error en la entrada o salida de datos.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                    HttpServletResponse response, 
                                    FilterChain filterChain) 
                                    throws ServletException, IOException{
        
        // 1. Extraemos la cabecera de autorizacion
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;
        
        // 2. Verificamos el prefijo estandar 'Bearer'
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            // Quitamos la palabra Bearer para quedarnos solo con churro de letras
            token = authHeader.substring(7);
            
            // 3. Usamos nuestra maquina de leer tokens para leer el nombre del dueño
            try{
                username = jwtUtils.getNombreUsuarioDeToken(token);
            }catch (Exception e){
                System.out.println("Token invalido o corrupto");
            }
        }
        
        // 3. Si hay usuario y no esta ya autenticado, procedemos a ficharlo
        if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
            // 4. Validacion tecnica del pasaporte (firma y caducidad)
            if(jwtUtils.validarToken(token)){
                
                // Recuperamos el rol para asignar permisos especificos
                String rol = jwtUtils.getRolDeToken(token);
                
                //Spring Security requiere que los roles internos lleven el prefijo ROLE_
                SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + rol);
                
                // 5. Creamos el objeto de autenticacion interno de Spring
                UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(
                                username, 
                                null, 
                                Collections.singletonList(authority)// antes pasabamos ArrayList<>()
                        );
                // 6. Establecemos la identidad del usuario en el contexto actual de la peticion
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // 7. Entregamos el control al siguiente filtro en la cadena
        filterChain.doFilter(request, response);
    }
}

