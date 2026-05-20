package com.floratrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada principal de la aplicación Spring Boot
 * @SpringBootApplication: combina @Configuration, @EnableAutoConfiguration, @ComponentScan
 * - Detecta todas las clases @Component, @Service, @Controller, etc. en el paquete
 * - Configura automáticamente Spring, Hibernate, aplicación web
 * - Inicia servidor Tomcat en puerto 8080 (por defecto)
 */
@SpringBootApplication
public class FloratrackApplication {

    // main(): Punto de entrada - inicia la aplicación
    // SpringApplication.run(): crea ApplicationContext, inicia servidor, carga BD
    public static void main(String[] args) {
        SpringApplication.run(FloratrackApplication.class, args);
    }

}
