package com.amparosalud.autorizaciones;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;

// Los perfiles vienen de tokens: no hace falta el usuario por defecto de Spring Security
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class AutorizacionesApplication {

	public static void main(String[] args) {
		SpringApplication.run(AutorizacionesApplication.class, args);
	}

}
