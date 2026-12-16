package com.ejemplo.msconsumo.feign;

import com.ejemplo.msconsumo.exception.NegocioException;
import feign.FeignException;
import org.springframework.http.HttpStatus;

import java.util.function.Supplier;

/**
 * Envuelve las llamadas Feign (protegidas por el Circuit Breaker) y traduce sus errores:
 * 404 -> null (no existe), 4xx -> el mensaje del otro microservicio,
 * caído / circuito abierto / timeout -> 503 "servicio no disponible".
 */
public final class Remoto {

    private Remoto() {
    }

    public static <T> T llamar(String servicio, Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (RuntimeException e) {
            FeignException fe = buscarFeign(e);
            if (fe != null && fe.status() == 404) {
                return null;
            }
            if (fe != null && fe.status() >= 400 && fe.status() < 500) {
                throw new NegocioException(HttpStatus.valueOf(fe.status()), mensaje(fe, servicio));
            }
            throw new NegocioException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El servicio de " + servicio + " no está disponible, intente en unos segundos");
        }
    }

    public static void ejecutar(String servicio, Runnable llamada) {
        llamar(servicio, () -> {
            llamada.run();
            return null;
        });
    }

    private static FeignException buscarFeign(Throwable t) {
        while (t != null) {
            if (t instanceof FeignException fe) {
                return fe;
            }
            t = t.getCause();
        }
        return null;
    }

    /** Extrae el texto de {"mensaje":"..."} que devuelve el GlobalExceptionHandler del otro servicio. */
    private static String mensaje(FeignException fe, String servicio) {
        String cuerpo = fe.contentUTF8();
        String clave = "\"mensaje\":\"";
        int i = cuerpo == null ? -1 : cuerpo.indexOf(clave);
        if (i < 0) {
            return "Error en el servicio de " + servicio;
        }
        int inicio = i + clave.length();
        int fin = cuerpo.indexOf('"', inicio);
        return fin > inicio ? cuerpo.substring(inicio, fin) : "Error en el servicio de " + servicio;
    }
}
