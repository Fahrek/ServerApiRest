

package com.minicafe.server.config;


import com.minicafe.server.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * Clase de configuracion principal de Spring Security.
 * Define las reglas de autorizacion, el cifrado de contrasenyas y la integracion
 * del filtro JWT para gestionar el acceso basado en roles.
 * @author Pablo
 * @version 1.0
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Constructor por defecto
     */
    public SecurityConfig(){}
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter; // El portero que compruebqa si el token es valido
    
    /**
     * Define el algoritmo de cifrado para las contrasenyas de usuarios.
     * Se utiliza BCrypt, un estandard de la industria que incluye 'salting' automatico.
     * @return Una instancia de {@link BCryptPasswordEncoder}. 
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Configura la cadena de filtros de seguridad (Security Filter Chain).
     * Establece rutas que son accesibles publicamente y cuales requieren autenticacion o roles especificos (ADMIN/USER).
     * @param http Objeto de configuracion de seguridad de Spring.
     * @return El filtro de seguridad de Spring.
     * @throws Exception Si ocurre un error durante la configuracion. 
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Desactivado para facilitar pruebas con clientes REST (Postman)
            // Establecemos una politica de sesion sin estado (stateless), gracias a JwtAuthenticationFilter que 'matricula' al usuario
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // 1. ENDPOINTS PUBLICOS: para el registro y acceso inicial
                .requestMatchers("/auth/login", "/auth/register").permitAll() 
                // Acceso publico a las imagenes de los recursos
                .requestMatchers("/juegos/imagen/**").permitAll()
                // Permitir acceso a la documentación de Swagger
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                
                // 2. ENDPOINTS COMPARTIDOS (USER y ADMIN)
                // Cualquier usuario logeado puede consultar el catálogo
                .requestMatchers(HttpMethod.GET, "/juegos/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/categorias/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/turnos/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/mesas/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/reservas/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/reservas/mis-reservas/**").hasAnyRole("USER", "ADMIN")
                    
                // El Logout requiere estar autenticado (tener Token)
                .requestMatchers("/auth/logout").authenticated()

                // 3. ENDPOINTS EXCLUSIVOS (Solo ADMIN)
                // Gestión de juegos (crear, editar, borrar)
                .requestMatchers(HttpMethod.POST, "/juegos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/juegos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/juegos/**").hasRole("ADMIN")
                    
                // Gestión de categorías (crear, editar, borrar)
                .requestMatchers(HttpMethod.POST, "/categorias/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/categorias/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/categorias/**").hasRole("ADMIN") 
                    
                // Gestion de usuarios (listar, crear, editar, borrar)
                .requestMatchers(HttpMethod.GET, "/usuarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/usuarios/**").hasRole("ADMIN")    
                .requestMatchers(HttpMethod.PUT, "/usuarios/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/usuarios/**").hasRole("ADMIN")
                    
                // Gestion de turnos (crear, editar, borrar)
                .requestMatchers(HttpMethod.POST, "/turnos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/turnos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/turnos/**").hasRole("ADMIN")
                    
                // Gestión de MESAS (crear, editar, borrar)
                .requestMatchers(HttpMethod.POST, "/mesas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/mesas/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/mesas/**").hasRole("ADMIN")
                    
                    // Gestion de reservas
                    .requestMatchers(HttpMethod.GET, "/reservas").hasRole("ADMIN")
                    
                // 4. SEGURIDAD POR DEFECTO
                .anyRequest().authenticated()
            )
            // Inyectamos nuestro filtro personalizado antes del filtro estándar de autenticacion
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
