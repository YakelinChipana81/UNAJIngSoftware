package com.ejemplo.msreserva.repository;

import com.ejemplo.msreserva.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    List<Reserva> findAllByOrderByIdDesc();

    List<Reserva> findByEstadoOrderByIdDesc(String estado);

    /** Reservas activas de una habitación que se cruzan con el rango [ingreso, salida). */
    @Query("select r from Reserva r where r.habitacionId = :habitacionId and r.estado in ('RESERVADA','HOSPEDADO') "
            + "and r.fechaIngreso < :salida and r.fechaSalida > :ingreso")
    List<Reserva> cruces(@Param("habitacionId") Integer habitacionId,
                         @Param("ingreso") LocalDate ingreso, @Param("salida") LocalDate salida);

    @Query("select distinct r.habitacionId from Reserva r where r.estado in ('RESERVADA','HOSPEDADO') "
            + "and r.fechaIngreso < :salida and r.fechaSalida > :ingreso")
    List<Integer> habitacionesOcupadas(@Param("ingreso") LocalDate ingreso, @Param("salida") LocalDate salida);

    long countByEstado(String estado);

    long countByEstadoAndFechaIngresoLessThanEqual(String estado, LocalDate fecha);

    long countByEstadoAndFechaSalidaLessThanEqual(String estado, LocalDate fecha);
}
