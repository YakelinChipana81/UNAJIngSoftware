package com.ejemplo.mshabitacion.config;

import com.ejemplo.mshabitacion.entity.Habitacion;
import com.ejemplo.mshabitacion.entity.TipoHabitacion;
import com.ejemplo.mshabitacion.repository.HabitacionRepository;
import com.ejemplo.mshabitacion.repository.TipoHabitacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga tipos y habitaciones de ejemplo la primera vez (base vacía). */
@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final TipoHabitacionRepository tipoRepository;
    private final HabitacionRepository habitacionRepository;

    @Override
    public void run(String... args) {
        if (tipoRepository.count() > 0) {
            return;
        }
        TipoHabitacion simple = tipo("Simple", "Cama de 1.5 plazas, ideal para viajeros", 1, 90.0);
        TipoHabitacion doble = tipo("Doble", "Dos camas de 1.5 plazas", 2, 150.0);
        TipoHabitacion matrimonial = tipo("Matrimonial", "Cama queen y calefacción", 2, 170.0);
        TipoHabitacion suite = tipo("Suite Vista al Lago", "Cama king, sala y vista al Titicaca", 3, 280.0);
        String[][] datos = {
                {"101", "1", "S"}, {"102", "1", "S"}, {"103", "1", "D"}, {"104", "1", "D"},
                {"201", "2", "M"}, {"202", "2", "M"}, {"203", "2", "D"}, {"204", "2", "S"},
                {"301", "3", "X"}, {"302", "3", "X"}, {"303", "3", "M"}};
        for (String[] d : datos) {
            Habitacion h = new Habitacion();
            h.setNumero(d[0]);
            h.setPiso(Integer.parseInt(d[1]));
            h.setEstado("DISPONIBLE");
            h.setTipo(switch (d[2]) {
                case "S" -> simple;
                case "D" -> doble;
                case "M" -> matrimonial;
                default -> suite;
            });
            habitacionRepository.save(h);
        }
    }

    private TipoHabitacion tipo(String nombre, String descripcion, int capacidad, double precio) {
        TipoHabitacion t = new TipoHabitacion();
        t.setNombre(nombre);
        t.setDescripcion(descripcion);
        t.setCapacidad(capacidad);
        t.setPrecioNoche(precio);
        return tipoRepository.save(t);
    }
}
