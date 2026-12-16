package com.ejemplo.mscatalogo.service.impl;

import com.ejemplo.mscatalogo.entity.Categoria;
import com.ejemplo.mscatalogo.entity.Producto;
import com.ejemplo.mscatalogo.exception.NegocioException;
import com.ejemplo.mscatalogo.repository.CategoriaRepository;
import com.ejemplo.mscatalogo.repository.ProductoRepository;
import com.ejemplo.mscatalogo.service.ProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    @Override
    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    @Override
    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    @Override
    public Producto guardar(Producto producto) {
        validar(producto);
        return productoRepository.save(producto);
    }

    @Override
    public Producto actualizar(Integer id, Producto producto) {
        if (!productoRepository.existsById(id)) {
            throw new NegocioException(HttpStatus.NOT_FOUND, "El producto no existe");
        }
        producto.setId(id);
        validar(producto);
        return productoRepository.save(producto);
    }

    @Override
    public void eliminar(Integer id) {
        productoRepository.deleteById(id);
    }

    private void validar(Producto producto) {
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El nombre del producto es obligatorio");
        }
        if (producto.getPrecioVenta() == null || producto.getPrecioVenta() <= 0) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "El precio de venta debe ser mayor a 0");
        }
        Integer categoriaId = producto.getCategoria() == null ? null : producto.getCategoria().getId();
        Categoria categoria = categoriaId == null ? null : categoriaRepository.findById(categoriaId).orElse(null);
        if (categoria == null) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "La categoría no existe");
        }
        producto.setNombre(producto.getNombre().trim());
        producto.setCategoria(categoria);
    }
}
