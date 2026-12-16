package com.ejemplo.mspago;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Pagos", version = "1.0", description = "Adelantos y pagos de estadía (efectivo, tarjeta, Yape, Plin)"))
public class MsPagoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsPagoServiceApplication.class, args);
    }
}
