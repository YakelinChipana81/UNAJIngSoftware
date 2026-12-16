package com.ejemplo.msinventariohotel.config;

import com.ejemplo.msinventariohotel.entity.Insumo;
import com.ejemplo.msinventariohotel.repository.InsumoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final InsumoRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        guardar("Agua mineral 625 ml", "MINIBAR", "botella", 48, 12, 1.20);
        guardar("Inca Kola 500 ml", "MINIBAR", "botella", 36, 10, 1.80);
        guardar("Cerveza Cusqueña 330 ml", "MINIBAR", "lata", 24, 8, 3.50);
        guardar("Chocolate Sublime", "MINIBAR", "unidad", 30, 10, 1.00);
        guardar("Papas fritas Lay's", "MINIBAR", "bolsa", 6, 10, 1.50);
        guardar("Filtrantes de mate de coca", "ALIMENTOS", "sobre", 200, 50, 0.20);
        guardar("Jabón de tocador", "AMENITIES", "unidad", 120, 30, 0.80);
        guardar("Shampoo 30 ml", "AMENITIES", "frasco", 90, 30, 1.10);
        guardar("Papel higiénico", "LIMPIEZA", "rollo", 80, 40, 0.90);
        guardar("Detergente 1 kg", "LIMPIEZA", "bolsa", 4, 5, 9.50);
    }

    private void guardar(String nombre, String categoria, String unidad, int stock, int minimo, double costo) {
        Insumo i = new Insumo();
        i.setNombre(nombre);
        i.setCategoria(categoria);
        i.setUnidad(unidad);
        i.setStock(stock);
        i.setStockMinimo(minimo);
        i.setCostoUnitario(costo);
        repository.save(i);
    }
}
