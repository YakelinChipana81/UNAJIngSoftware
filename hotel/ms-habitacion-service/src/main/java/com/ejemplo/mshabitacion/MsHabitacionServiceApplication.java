package com.ejemplo.mshabitacion;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Habitaciones", version = "1.0", description = "Tipos de habitación, tarifas y estado de cada habitación"))
public class MsHabitacionServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsHabitacionServiceApplication.class, args);
    }
}
