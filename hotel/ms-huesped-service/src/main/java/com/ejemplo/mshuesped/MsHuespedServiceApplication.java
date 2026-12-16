package com.ejemplo.mshuesped;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Huéspedes", version = "1.0", description = "Registro de huéspedes"))
public class MsHuespedServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsHuespedServiceApplication.class, args);
    }
}
