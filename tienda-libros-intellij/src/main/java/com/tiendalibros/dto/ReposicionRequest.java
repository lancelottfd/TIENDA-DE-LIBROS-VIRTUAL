package com.tiendalibros.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/** Orden de reposición de inventario: una o varias líneas (libro + cantidad). */
public record ReposicionRequest(
        @NotEmpty(message = "La orden debe tener al menos un libro")
        List<@Valid ItemReposicion> items) {
}
