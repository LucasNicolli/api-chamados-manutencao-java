package br.com.lucasnicolli.chamados.service;

import br.com.lucasnicolli.chamados.dto.ChamadoRequest;
import br.com.lucasnicolli.chamados.exception.RecursoNaoEncontradoException;
import br.com.lucasnicolli.chamados.exception.RegraDeNegocioException;
import br.com.lucasnicolli.chamados.model.Chamado;
import br.com.lucasnicolli.chamados.model.Prioridade;
import br.com.lucasnicolli.chamados.model.StatusChamado;
import br.com.lucasnicolli.chamados.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChamadoService {

    private final ChamadoRepository repository;

    public ChamadoService(ChamadoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Chamado criar(ChamadoRequest request) {
        Chamado chamado = new Chamado(
                request.cliente(),
                request.descricao(),
                request.prioridade(),
                request.tecnicoResponsavel()
        );
        return repository.save(chamado);
    }

    @Transactional(readOnly = true)
    public List<Chamado> listar(StatusChamado status, Prioridade prioridade) {
        if (status != null && prioridade != null) {
            return repository.findByStatusAndPrioridadeOrderByCriadoEmDesc(status, prioridade);
        }
        if (status != null) {
            return repository.findByStatusOrderByCriadoEmDesc(status);
        }
        if (prioridade != null) {
            return repository.findByPrioridadeOrderByCriadoEmDesc(prioridade);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Chamado buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public List<Chamado> listarPorTecnico(String tecnicoResponsavel) {
        return repository.findByTecnicoResponsavelContainingIgnoreCaseOrderByCriadoEmDesc(tecnicoResponsavel);
    }

    @Transactional
    public Chamado atualizar(Long id, ChamadoRequest request) {
        Chamado chamado = buscarPorId(id);
        garantirEditavel(chamado);
        chamado.atualizarDados(
                request.cliente(),
                request.descricao(),
                request.prioridade(),
                request.tecnicoResponsavel()
        );
        return repository.save(chamado);
    }

    @Transactional
    public Chamado alterarStatus(Long id, StatusChamado novoStatus) {
        Chamado chamado = buscarPorId(id);
        validarTransicao(chamado.getStatus(), novoStatus);
        chamado.alterarStatus(novoStatus);
        return repository.save(chamado);
    }

    @Transactional
    public void excluir(Long id) {
        Chamado chamado = buscarPorId(id);
        repository.delete(chamado);
    }

    private void garantirEditavel(Chamado chamado) {
        if (chamado.getStatus() == StatusChamado.CONCLUIDO || chamado.getStatus() == StatusChamado.CANCELADO) {
            throw new RegraDeNegocioException("Chamado concluído ou cancelado não pode ser editado");
        }
    }

    private void validarTransicao(StatusChamado atual, StatusChamado novo) {
        if (atual == novo) {
            return;
        }
        boolean permitida = switch (atual) {
            case ABERTO -> novo == StatusChamado.EM_ANDAMENTO || novo == StatusChamado.CANCELADO;
            case EM_ANDAMENTO -> novo == StatusChamado.CONCLUIDO
                    || novo == StatusChamado.ABERTO
                    || novo == StatusChamado.CANCELADO;
            case CONCLUIDO, CANCELADO -> false;
        };
        if (!permitida) {
            throw new RegraDeNegocioException(
                    "Transição de status não permitida: " + atual + " -> " + novo);
        }
    }
}
