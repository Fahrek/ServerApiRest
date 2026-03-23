package com.minicafe.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal que inicia la aplicacion Spring Boot para el servidor.
 * @author Pablo
 */
@SpringBootApplication
public class ServerApplication {

    /**
     * Constructor por defecto.
     */
    public ServerApplication(){}
    
    /**
     * Metodo de entrada principal del programa
     * @param args Argumentos de linea de comandos.
     */
    public static void main(String[] args) {
		SpringApplication.run(ServerApplication.class, args);
    }

}
