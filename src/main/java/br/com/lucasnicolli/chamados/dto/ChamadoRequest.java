package br.com.lucasnicolli.chamados.dto;

import br.com.lucasnicolli.chamados.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoRequest(

        @NotBlank(message = "O cliente é obrigatório")
        @Size(max = 120, message = "O cliente deve ter no máximo 120 caracteres")
        String cliente,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(min = 10, max = 1000, message = "A descrição deve ter entre 10 e 1000 caracteres")
        String descricao,

        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade,

        @Size(max = 120, message = "O técnico responsável deve ter no máximo 120 caracteres")
        String tecnicoResponsavel
) {
}
