package br.com.mariaclara.helpdesk.chamado;

import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.AtualizarStatusRequest;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoDetalhe;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoResumo;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.MensagemRequest;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.MensagemResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API do suporte. Todas as rotas /api/suporte/** exigem login (veja SecurityConfig).
 * Repare que NÃO existe rota para criar chamado aqui: quem abre chamado é o usuário.
 *
 *   GET   /api/suporte/chamados              lista a fila (filtros ?status= e ?prioridade=)
 *   GET   /api/suporte/chamados/{id}         detalhes + chat
 *   PATCH /api/suporte/chamados/{id}/status  muda o status
 *   POST  /api/suporte/chamados/{id}/assumir assume o atendimento
 *   POST  /api/suporte/chamados/{id}/mensagens responde no chat
 */
@RestController
@RequestMapping("/api/suporte/chamados")
public class ChamadoSuporteController {

    private final ChamadoService service;

    public ChamadoSuporteController(ChamadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ChamadoResumo> listar(@RequestParam(required = false) Status status,
                                      @RequestParam(required = false) Prioridade prioridade) {
        return service.listar(status, prioridade);
    }

    @GetMapping("/{id}")
    public ChamadoDetalhe detalhar(@PathVariable Long id) {
        return service.detalhar(id);
    }

    @PatchMapping("/{id}/status")
    public ChamadoDetalhe atualizarStatus(@PathVariable Long id,
                                          @Valid @RequestBody AtualizarStatusRequest requisicao) {
        return service.atualizarStatus(id, requisicao.status());
    }

    @PostMapping("/{id}/assumir")
    public ChamadoDetalhe assumir(@PathVariable Long id, Authentication autenticacao) {
        return service.assumir(id, autenticacao.getName());
    }

    @PostMapping("/{id}/mensagens")
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemResponse responder(@PathVariable Long id,
                                      @Valid @RequestBody MensagemRequest requisicao,
                                      Authentication autenticacao) {
        return service.mensagemDoSuporte(id, autenticacao.getName(), requisicao.texto());
    }
}
