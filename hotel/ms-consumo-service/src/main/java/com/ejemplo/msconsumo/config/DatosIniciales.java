package com.ejemplo.msconsumo.config;

import com.ejemplo.msconsumo.entity.ServicioExtra;
import com.ejemplo.msconsumo.repository.ServicioExtraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final ServicioExtraRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            datosBase();
        }
        // Minibar (se vincula al inventario desde la pantalla de servicios o por API)
        guardarSiFalta("Agua mineral (minibar)", "MINIBAR", 5.0);
        guardarSiFalta("Inca Kola (minibar)", "MINIBAR", 6.0);
        guardarSiFalta("Cerveza Cusqueña (minibar)", "MINIBAR", 12.0);
        guardarSiFalta("Chocolate (minibar)", "MINIBAR", 4.0);
        guardarSiFalta("Papas fritas (minibar)", "MINIBAR", 5.0);
    }

    private void datosBase() {
        guardar("Desayuno andino", "ALIMENTOS", 25.0);
        guardar("Almuerzo con trucha del lago", "ALIMENTOS", 38.0);
        guardar("Mate de coca", "ALIMENTOS", 5.0);
        guardar("Tour Islas de los Uros", "TOURS", 60.0);
        guardar("Tour Sillustani", "TOURS", 70.0);
        guardar("Lavandería (por kg)", "LAVANDERIA", 12.0);
        guardar("Traslado aeropuerto Juliaca", "TRASLADOS", 45.0);
    }

    private void guardarSiFalta(String nombre, String categoria, double precio) {
        if (repository.findAll().stream().noneMatch(s -> s.getNombre().equals(nombre))) {
            guardar(nombre, categoria, precio);
        }
    }

    private void guardar(String nombre, String categoria, double precio) {
        ServicioExtra s = new ServicioExtra();
        s.setNombre(nombre);
        s.setCategoria(categoria);
        s.setPrecio(precio);
        s.setActivo(true);
        repository.save(s);
    }
}
