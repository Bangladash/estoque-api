
package com.rancho.estoque_api.dto;

public record ResumoGastoDTO(
        String periodo,
        String deposito,
        long totalGasto
) {}