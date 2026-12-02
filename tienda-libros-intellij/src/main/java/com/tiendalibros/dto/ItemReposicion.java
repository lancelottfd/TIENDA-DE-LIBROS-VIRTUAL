package com.tiendalibros.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Una línea de la orden de reposición: qué libro y cuántas unidades ingresan. */
public record ItemReposicion(
        @NotNull(message = "El libro es obligatorio") Long libroId,
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor a cero") Integer cantidad) {
}
