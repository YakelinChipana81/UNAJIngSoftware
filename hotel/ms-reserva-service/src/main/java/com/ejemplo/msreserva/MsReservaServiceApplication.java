package com.ejemplo.msreserva;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@OpenAPIDefinition(info = @Info(title = "API Reservas", version = "1.0", description = "Transacciones del hotel: reservar, check-in, check-out y cancelar"))
public class MsReservaServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsReservaServiceApplication.class, args);
    }
}
