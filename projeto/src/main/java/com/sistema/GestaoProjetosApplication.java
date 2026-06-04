package com.sistema;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GestaoProjetosApplication {

    public static void main(String[] args) {
        // Este e o primeiro metodo executado quando clicamos em Run no NetBeans.
        // O Spring Boot inicia o servidor web e deixa o sistema disponivel no navegador.
        SpringApplication.run(GestaoProjetosApplication.class, args);
    }
}
