package com.ejemplo.mscompras;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Compras", version = "1.0", description = "Transacción de compra: proveedor, catálogo, caja (egreso) e inventario (entrada)"))
public class MsComprasServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsComprasServiceApplication.class, args);
    }
}
