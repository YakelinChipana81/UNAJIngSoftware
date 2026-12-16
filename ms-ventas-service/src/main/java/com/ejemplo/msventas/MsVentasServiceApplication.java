package com.ejemplo.msventas;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Ventas", version = "1.0", description = "Transacción de venta: cliente, catálogo, inventario (salida) y caja (ingreso)"))
public class MsVentasServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsVentasServiceApplication.class, args);
    }
}
