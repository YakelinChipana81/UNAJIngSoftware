package com.ejemplo.mshuesped.config;

import com.ejemplo.mshuesped.entity.Huesped;
import com.ejemplo.mshuesped.repository.HuespedRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DatosIniciales implements CommandLineRunner {

    private final HuespedRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        guardar("70123456", "Rosa", "Mamani Quispe", "951234567", "rosa.mamani@gmail.com", "Juliaca");
        guardar("45678912", "Carlos", "Condori Apaza", "984561237", "ccondori@hotmail.com", "Arequipa");
        guardar("X1234567", "Emma", "Schneider", "+49 1512 3456789", "emma.s@web.de", "Alemania");
        guardar("PA987654", "Lucas", "Martin", "+33 6 12 34 56 78", "lucas.martin@gmail.com", "Francia");
    }

    private void guardar(String doc, String nombres, String apellidos, String tel, String email, String proc) {
        Huesped h = new Huesped();
        h.setDocumento(doc);
        h.setNombres(nombres);
        h.setApellidos(apellidos);
        h.setTelefono(tel);
        h.setEmail(email);
        h.setProcedencia(proc);
        repository.save(h);
    }
}
