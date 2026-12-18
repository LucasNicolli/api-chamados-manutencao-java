package br.com.lucasnicolli.chamados.service;

import br.com.lucasnicolli.chamados.dto.ChamadoRequest;
import br.com.lucasnicolli.chamados.exception.RecursoNaoEncontradoException;
import br.com.lucasnicolli.chamados.exception.RegraDeNegocioException;
import br.com.lucasnicolli.chamados.model.Chamado;
import br.com.lucasnicolli.chamados.model.Prioridade;
import br.com.lucasnicolli.chamados.model.StatusChamado;
import br.com.lucasnicolli.chamados.repository.ChamadoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock
    private ChamadoRepository repository;

    @InjectMocks
    private ChamadoService service;

    private ChamadoRequest requestPadrao() {
        return new ChamadoRequest(
                "Condomínio Atlântico",
                "Quadro de distribuição com disjuntor desarmando",
                Prioridade.ALTA,
                "Lucas"
        );
    }

    @Test
    void deveCriarChamadoComStatusAberto() {
        when(repository.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Chamado criado = service.criar(requestPadrao());

        assertEquals(StatusChamado.ABERTO, criado.getStatus());
        assertEquals("Condomínio Atlântico", criado.getCliente());
        assertEquals(Prioridade.ALTA, criado.getPrioridade());
        verify(repository).save(any(Chamado.class));
    }

    @Test
    void deveFiltrarPorStatusEPrioridade() {
        Chamado chamado = new Chamado("Cliente A", "Troca de tomadas do salão", Prioridade.MEDIA, "Lucas");
        when(repository.findByStatusAndPrioridadeOrderByCriadoEmDesc(StatusChamado.ABERTO, Prioridade.MEDIA))
                .thenReturn(List.of(chamado));

        List<Chamado> resultado = service.listar(StatusChamado.ABERTO, Prioridade.MEDIA);

        assertEquals(1, resultado.size());
    }

    @Test
    void deveLancarExcecaoQuandoChamadoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveConcluirChamadoEmAndamentoERegistrarData() {
        Chamado chamado = new Chamado("Cliente B", "Instalação de luminárias", Prioridade.BAIXA, "Lucas");
        chamado.alterarStatus(StatusChamado.EM_ANDAMENTO);
        when(repository.findById(1L)).thenReturn(Optional.of(chamado));
        when(repository.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Chamado concluido = service.alterarStatus(1L, StatusChamado.CONCLUIDO);

        assertEquals(StatusChamado.CONCLUIDO, concluido.getStatus());
        assertNotNull(concluido.getConcluidoEm());
    }

    @Test
    void naoDevePermitirConcluirChamadoAbertoDiretamente() {
        Chamado chamado = new Chamado("Cliente C", "Manutenção do portão eletrônico", Prioridade.URGENTE, null);
        when(repository.findById(2L)).thenReturn(Optional.of(chamado));

        assertThrows(RegraDeNegocioException.class,
                () -> service.alterarStatus(2L, StatusChamado.CONCLUIDO));
    }

    @Test
    void naoDeveEditarChamadoCancelado() {
        Chamado chamado = new Chamado("Cliente D", "Revisão da rede elétrica", Prioridade.MEDIA, "Lucas");
        chamado.alterarStatus(StatusChamado.CANCELADO);
        when(repository.findById(3L)).thenReturn(Optional.of(chamado));

        assertThrows(RegraDeNegocioException.class, () -> service.atualizar(3L, requestPadrao()));
    }
}
