
package com.rancho.estoque_api.dto;

import jakarta.validation.constraints.NotBlank;

public record ResetSenhaDTO(@NotBlank String novaSenha) {}