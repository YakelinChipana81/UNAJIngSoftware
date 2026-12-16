package com.ejemplo.mscaja;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Caja", version = "1.0",
        description = "Ingresos (ventas) y egresos (compras) de dinero"))
public class MsCajaServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsCajaServiceApplication.class, args);
    }
}
