
package com.tiendalibros.service;

import com.tiendalibros.dto.ItemReposicion;
import com.tiendalibros.exception.ConflictoException;
import com.tiendalibros.model.Libro;
import com.tiendalibros.repository.LibroRepository;
import org.springframework.stereotype.Service;
import com.tiendalibros.model.MovimientoInventario;
import com.tiendalibros.repository.MovimientoInventarioRepository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class LibroService {

    private final LibroRepository repository;
    private final MovimientoInventarioRepository movimientoRepository;

    public LibroService(
            LibroRepository repository,
            MovimientoInventarioRepository movimientoRepository) {

        this.repository = repository;
        this.movimientoRepository = movimientoRepository;
    }

    public Libro crear(Libro libro) {
        libro.setId(null);
        if (libro.getIsbn() != null && !libro.getIsbn().isBlank()
                && repository.existsByIsbn(libro.getIsbn())) {
            throw new ConflictoException("Ya existe un libro con el ISBN " + libro.getIsbn());
        }
        return repository.save(libro);
    }

    public List<Libro> listar() {
        return repository.findAll();
    }

    public Libro obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Libro no encontrado"));
    }

    public Libro actualizar(Long id, Libro datos) {
        Libro libro = obtenerPorId(id);

        if (datos.getIsbn() != null && !datos.getIsbn().isBlank()
                && repository.existsByIsbnAndIdNot(datos.getIsbn(), id)) {
            throw new ConflictoException("Ya existe un libro con el ISBN " + datos.getIsbn());
        }

        libro.setIsbn(datos.getIsbn());
        libro.setTitulo(datos.getTitulo());
        libro.setAutor(datos.getAutor());
        libro.setPrecio(datos.getPrecio());
        libro.setStock(datos.getStock());
        libro.setCategoriaId(datos.getCategoriaId());
        libro.setTipo(datos.getTipo());

        return repository.save(libro);
    }

    public void eliminar(Long id) {
        Libro libro = obtenerPorId(id);
        repository.delete(libro);
    }

    public List<Libro> buscarLibrosConStockBajo(Integer cantidad) {
        return repository.buscarLibrosConStockBajo(cantidad);
    }


    @Transactional
    public MovimientoInventario registrarSalida(
            Long libroId, Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a cero");
        }

        Libro libro = obtenerPorId(libroId);

        if (libro.getStock() == null ||
                libro.getStock() < cantidad) {

            throw new IllegalArgumentException(
                    "Stock insuficiente");
        }

        libro.setStock(libro.getStock() - cantidad);

        repository.save(libro);

        MovimientoInventario movimiento =
                new MovimientoInventario(
                        libro, cantidad, "SALIDA");

        return movimientoRepository.save(movimiento);
    }

    /**
     * Orden de reposición: suma stock a varios libros en una sola transacción.
     * Si una línea falla (libro inexistente, cantidad inválida) no se aplica ninguna.
     */
    @Transactional
    public List<MovimientoInventario> registrarReposicion(List<ItemReposicion> items) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException(
                    "La orden debe tener al menos un libro");
        }

        List<MovimientoInventario> movimientos = new java.util.ArrayList<>();

        for (ItemReposicion item : items) {
            if (item.cantidad() == null || item.cantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor a cero");
            }

            Libro libro = obtenerPorId(item.libroId());
            int stockActual = libro.getStock() == null ? 0 : libro.getStock();
            libro.setStock(stockActual + item.cantidad());
            repository.save(libro);

            movimientos.add(movimientoRepository.save(
                    new MovimientoInventario(libro, item.cantidad(), "ENTRADA")));
        }

        return movimientos;
    }
}
