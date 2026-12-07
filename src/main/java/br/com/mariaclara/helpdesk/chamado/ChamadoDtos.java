package br.com.mariaclara.helpdesk.chamado;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

/**
 * DTOs (Data Transfer Objects): são os "formulários" de entrada e saída da API.
 * Usamos DTOs em vez de expor a entidade diretamente para controlar exatamente o que
 * sai (por exemplo, o código de acesso nunca aparece numa listagem).
 */
public final class ChamadoDtos {

    private ChamadoDtos() {
    }

    // ---------- Entrada ----------

    public record NovoChamadoRequest(
            @NotBlank(message = "Informe seu nome.")
            @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
            String nome,

            @NotBlank(message = "Informe seu e-mail.")
            @Email(message = "Informe um e-mail válido.")
            @Size(max = 150, message = "O e-mail pode ter no máximo 150 caracteres.")
            String email,

            @NotBlank(message = "Informe o título do chamado.")
            @Size(max = 120, message = "O título pode ter no máximo 120 caracteres.")
            String titulo,

            @NotBlank(message = "Descreva o problema.")
            @Size(max = 2000, message = "A descrição pode ter no máximo 2000 caracteres.")
            String descricao,

            @NotNull(message = "Escolha a prioridade.")
            Prioridade prioridade) {
    }

    public record MensagemRequest(
            @NotBlank(message = "Escreva uma mensagem.")
            @Size(max = 2000, message = "A mensagem pode ter no máximo 2000 caracteres.")
            String texto) {
    }

    public record AtualizarStatusRequest(
            @NotNull(message = "Informe o novo status.")
            Status status) {
    }

    // ---------- Saída ----------

    /** Resposta ao abrir um chamado: o número e o código secreto (mostrado uma única vez). */
    public record ChamadoCriadoResponse(Long id, String codigoAcesso) {
    }

    public record MensagemResponse(Long id, AutorMensagem autor, String nomeAutor,
                                   String texto, Instant criadoEm) {
    }

    /** Versão enxuta, usada na lista da fila do suporte. */
    public record ChamadoResumo(Long id, String titulo, String nomeSolicitante, Status status,
                                Prioridade prioridade, String atendente,
                                Instant criadoEm, Instant atualizadoEm) {
    }

    /** Versão completa, com o histórico do chat. */
    public record ChamadoDetalhe(Long id, String titulo, String descricao,
                                 String nomeSolicitante, String emailSolicitante,
                                 Status status, Prioridade prioridade, String atendente,
                                 Instant criadoEm, Instant atualizadoEm,
                                 List<MensagemResponse> mensagens) {
    }
}
