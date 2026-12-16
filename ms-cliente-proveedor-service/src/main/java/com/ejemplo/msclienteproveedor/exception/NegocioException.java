package com.ejemplo.msclienteproveedor.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Error de negocio que se devuelve al cliente como JSON {"mensaje": "..."}. */
@Getter
public class NegocioException extends RuntimeException {

    private final HttpStatus status;

    public NegocioException(HttpStatus status, String mensaje) {
        super(mensaje);
        this.status = status;
    }
}
