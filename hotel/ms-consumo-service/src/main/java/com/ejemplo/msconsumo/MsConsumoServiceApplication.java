package com.ejemplo.msconsumo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Consumos", version = "1.0", description = "Servicios extra (desayunos, tours, lavandería) cargados a la cuenta de la habitación"))
public class MsConsumoServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsConsumoServiceApplication.class, args);
    }
}
