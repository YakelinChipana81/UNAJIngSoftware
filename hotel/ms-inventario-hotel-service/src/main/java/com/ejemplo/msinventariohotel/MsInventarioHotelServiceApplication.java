package com.ejemplo.msinventariohotel;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Inventario del hotel", version = "1.0",
        description = "Stock de insumos (minibar, amenities, limpieza) y kárdex. Base H2 embebida"))
public class MsInventarioHotelServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsInventarioHotelServiceApplication.class, args);
    }
}
