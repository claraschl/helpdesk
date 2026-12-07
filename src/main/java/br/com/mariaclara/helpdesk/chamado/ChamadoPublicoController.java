package br.com.mariaclara.helpdesk.chamado;

import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoCriadoResponse;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoDetalhe;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.MensagemRequest;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.MensagemResponse;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.NovoChamadoRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API pública, usada pelo solicitante SEM login.
 *   POST /api/chamados                  abre um chamado (devolve número + código de acesso)
 *   GET  /api/chamados/{id}             consulta o chamado e o chat
 *   POST /api/chamados/{id}/mensagens   envia uma mensagem no chat
 *
 * O código de acesso viaja no cabeçalho X-Codigo-Acesso (e não na URL),
 * para não ficar registrado em históricos e logs.
 */
@RestController
@RequestMapping("/api/chamados")
public class ChamadoPublicoController {

    private static final String CABECALHO_CODIGO = "X-Codigo-Acesso";

    private final ChamadoService service;

    public ChamadoPublicoController(ChamadoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChamadoCriadoResponse abrir(@Valid @RequestBody NovoChamadoRequest requisicao) {
        return service.criar(requisicao);
    }

    @GetMapping("/{id}")
    public ChamadoDetalhe consultar(
            @PathVariable Long id,
            @RequestHeader(value = CABECALHO_CODIGO, required = false) String codigo) {
        return service.consultarComoUsuario(id, codigo);
    }

    @PostMapping("/{id}/mensagens")
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemResponse enviarMensagem(
            @PathVariable Long id,
            @RequestHeader(value = CABECALHO_CODIGO, required = false) String codigo,
            @Valid @RequestBody MensagemRequest requisicao) {
        return service.mensagemDoUsuario(id, codigo, requisicao.texto());
    }
}
