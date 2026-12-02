
package com.tiendalibros.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El título es obligatorio")
    @Column(nullable = false)
    private String titulo;

    @NotBlank(message = "El autor es obligatorio")
    private String autor;

    @Column(unique = true)
    private String isbn;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    private Double precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    /** Tipo de publicación: LIBRO, REVISTA, COMIC, MANGA, NOVELA_GRAFICA, PERIODICO u OTRO. */
    @Pattern(regexp = "LIBRO|REVISTA|COMIC|MANGA|NOVELA_GRAFICA|PERIODICO|OTRO",
            message = "El tipo debe ser LIBRO, REVISTA, COMIC, MANGA, NOVELA_GRAFICA, PERIODICO u OTRO")
    @Column(length = 30)
    private String tipo = "LIBRO";

    @Column(name = "categoria_id")
    private Long categoriaId;

    public Libro() {
    }

    public Libro(Long id, String titulo, String autor,
                 Double precio, Integer stock, Long categoriaId) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.precio = precio;
        this.stock = stock;
        this.categoriaId = categoriaId;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    /** Los registros antiguos (sin tipo) se muestran como LIBRO. */
    public String getTipo() { return tipo == null ? "LIBRO" : tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }
}

