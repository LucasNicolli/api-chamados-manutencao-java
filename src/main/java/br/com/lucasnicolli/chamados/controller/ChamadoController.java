package br.com.lucasnicolli.chamados.controller;

import br.com.lucasnicolli.chamados.dto.ChamadoRequest;
import br.com.lucasnicolli.chamados.dto.ChamadoResponse;
import br.com.lucasnicolli.chamados.dto.StatusRequest;
import br.com.lucasnicolli.chamados.model.Prioridade;
import br.com.lucasnicolli.chamados.model.StatusChamado;
import br.com.lucasnicolli.chamados.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody ChamadoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ChamadoResponse.de(service.criar(request)));
    }

    @GetMapping
    public List<ChamadoResponse> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade) {
        return service.listar(status, prioridade).stream()
                .map(ChamadoResponse::de)
                .toList();
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscarPorId(@PathVariable Long id) {
        return ChamadoResponse.de(service.buscarPorId(id));
    }

    @GetMapping("/tecnico/{nome}")
    public List<ChamadoResponse> listarPorTecnico(@PathVariable String nome) {
        return service.listarPorTecnico(nome).stream()
                .map(ChamadoResponse::de)
                .toList();
    }

    @PutMapping("/{id}")
    public ChamadoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ChamadoRequest request) {
        return ChamadoResponse.de(service.atualizar(id, request));
    }

    @PatchMapping("/{id}/status")
    public ChamadoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return ChamadoResponse.de(service.alterarStatus(id, request.status()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
