package br.com.lucasnicolli.chamados.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "chamados")
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String cliente;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusChamado status;

    @Column(length = 120)
    private String tecnicoResponsavel;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(nullable = false)
    private LocalDateTime atualizadoEm;

    private LocalDateTime concluidoEm;

    protected Chamado() {
    }

    public Chamado(String cliente, String descricao, Prioridade prioridade, String tecnicoResponsavel) {
        this.cliente = cliente;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.tecnicoResponsavel = tecnicoResponsavel;
        this.status = StatusChamado.ABERTO;
    }

    @PrePersist
    void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public void atualizarDados(String cliente, String descricao, Prioridade prioridade, String tecnicoResponsavel) {
        this.cliente = cliente;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.tecnicoResponsavel = tecnicoResponsavel;
    }

    public void alterarStatus(StatusChamado novoStatus) {
        this.status = novoStatus;
        this.concluidoEm = novoStatus == StatusChamado.CONCLUIDO ? LocalDateTime.now() : null;
    }

    public Long getId() { return id; }
    public String getCliente() { return cliente; }
    public String getDescricao() { return descricao; }
    public Prioridade getPrioridade() { return prioridade; }
    public StatusChamado getStatus() { return status; }
    public String getTecnicoResponsavel() { return tecnicoResponsavel; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public LocalDateTime getConcluidoEm() { return concluidoEm; }
}
