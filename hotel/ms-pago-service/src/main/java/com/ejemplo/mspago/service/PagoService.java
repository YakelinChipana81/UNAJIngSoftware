package com.ejemplo.mspago.service;

import com.ejemplo.mspago.dto.ResumenPago;
import com.ejemplo.mspago.entity.Pago;

import java.util.List;

public interface PagoService {
    List<Pago> listar();
    List<Pago> porReserva(Integer reservaId);
    Pago registrar(Pago pago);
    void eliminar(Integer id);
    ResumenPago resumen();
}
