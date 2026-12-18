package br.com.lucasnicolli.chamados.repository;

import br.com.lucasnicolli.chamados.model.Chamado;
import br.com.lucasnicolli.chamados.model.Prioridade;
import br.com.lucasnicolli.chamados.model.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findByStatusOrderByCriadoEmDesc(StatusChamado status);

    List<Chamado> findByPrioridadeOrderByCriadoEmDesc(Prioridade prioridade);

    List<Chamado> findByStatusAndPrioridadeOrderByCriadoEmDesc(StatusChamado status, Prioridade prioridade);

    List<Chamado> findByTecnicoResponsavelContainingIgnoreCaseOrderByCriadoEmDesc(String tecnicoResponsavel);
}
