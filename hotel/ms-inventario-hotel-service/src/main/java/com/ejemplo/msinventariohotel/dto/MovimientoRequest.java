package com.ejemplo.msinventariohotel.dto;

/** Entrada o salida de stock. Lo envía recepción (reposición) o ms-consumo-service por Feign. */
public record MovimientoRequest(Integer insumoId, Integer cantidad, String referencia, String motivo) {
}
