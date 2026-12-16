package com.ejemplo.msinventario;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Inventario", version = "1.0",
        description = "Stock por producto y kárdex de entradas (compras) y salidas (ventas)"))
public class MsInventarioServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsInventarioServiceApplication.class, args);
    }
}
