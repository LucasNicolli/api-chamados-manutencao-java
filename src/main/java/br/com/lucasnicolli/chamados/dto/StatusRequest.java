package br.com.lucasnicolli.chamados.dto;

import br.com.lucasnicolli.chamados.model.StatusChamado;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(

        @NotNull(message = "O status é obrigatório")
        StatusChamado status
) {
}
