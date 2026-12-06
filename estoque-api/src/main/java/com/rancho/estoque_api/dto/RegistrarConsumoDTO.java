package com.rancho.estoque_api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record RegistrarConsumoDTO(
        @NotNull Long alimentoId,
        @NotNull @Min(1) Integer quantidadeGasta,
        LocalDate dataMovimentacao
) {}