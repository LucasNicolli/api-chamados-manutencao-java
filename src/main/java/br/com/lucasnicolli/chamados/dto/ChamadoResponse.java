package br.com.lucasnicolli.chamados.dto;

import br.com.lucasnicolli.chamados.model.Chamado;
import br.com.lucasnicolli.chamados.model.Prioridade;
import br.com.lucasnicolli.chamados.model.StatusChamado;

import java.time.LocalDateTime;

public record ChamadoResponse(
        Long id,
        String cliente,
        String descricao,
        Prioridade prioridade,
        StatusChamado status,
        String tecnicoResponsavel,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm,
        LocalDateTime concluidoEm
) {

    public static ChamadoResponse de(Chamado chamado) {
        return new ChamadoResponse(
                chamado.getId(),
                chamado.getCliente(),
                chamado.getDescricao(),
                chamado.getPrioridade(),
                chamado.getStatus(),
                chamado.getTecnicoResponsavel(),
                chamado.getCriadoEm(),
                chamado.getAtualizadoEm(),
                chamado.getConcluidoEm()
        );
    }
}
