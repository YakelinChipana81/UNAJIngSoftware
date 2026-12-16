package com.ejemplo.msclienteproveedor;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API Clientes y Proveedores", version = "1.0",
        description = "Microservicio de clientes (ventas) y proveedores (compras)"))
public class MsClienteProveedorServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsClienteProveedorServiceApplication.class, args);
    }
}
