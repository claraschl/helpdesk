package br.com.mariaclara.helpdesk.chamado;

import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoCriadoResponse;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoDetalhe;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoResumo;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.MensagemResponse;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.NovoChamadoRequest;
import br.com.mariaclara.helpdesk.erro.NaoEncontradoException;
import br.com.mariaclara.helpdesk.erro.RegraNegocioException;
import br.com.mariaclara.helpdesk.seguranca.UsuarioSuporte;
import br.com.mariaclara.helpdesk.seguranca.UsuarioSuporteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;

/**
 * Regras de negócio dos chamados. O controller só recebe/devolve dados;
 * as decisões ("quem pode o quê", "o que acontece quando...") ficam aqui.
 */
@Service
public class ChamadoService {

    // Sem 0/O e 1/I para o código não ser confundido ao ser digitado.
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int TAMANHO_CODIGO = 8;
    private static final String MSG_NAO_ENCONTRADO = "Chamado não encontrado ou código de acesso inválido.";

    private final SecureRandom random = new SecureRandom();
    private final ChamadoRepository chamados;
    private final MensagemRepository mensagens;
    private final UsuarioSuporteRepository usuarios;

    public ChamadoService(ChamadoRepository chamados, MensagemRepository mensagens,
                          UsuarioSuporteRepository usuarios) {
        this.chamados = chamados;
        this.mensagens = mensagens;
        this.usuarios = usuarios;
    }

    // =====================================================================
    // Lado do USUÁRIO (sem login: protocolo + código de acesso)
    // =====================================================================

    @Transactional
    public ChamadoCriadoResponse criar(NovoChamadoRequest req) {
        String codigo = gerarCodigo();
        Chamado chamado = new Chamado(
                req.nome().trim(), req.email().trim(), req.titulo().trim(),
                req.descricao().trim(), req.prioridade(), codigo);
        chamados.save(chamado);
        return new ChamadoCriadoResponse(chamado.getId(), formatarCodigo(codigo));
    }

    @Transactional(readOnly = true)
    public ChamadoDetalhe consultarComoUsuario(Long id, String codigo) {
        return montarDetalhe(buscarComCodigo(id, codigo));
    }

    @Transactional
    public MensagemResponse mensagemDoUsuario(Long id, String codigo, String texto) {
        Chamado chamado = buscarComCodigo(id, codigo);
        if (chamado.getStatus() == Status.FECHADO) {
            throw new RegraNegocioException(
                    "Este chamado está fechado. Abra um novo chamado se precisar de ajuda.");
        }
        // Se o usuário responde a um chamado já resolvido, ele volta a ser atendido.
        if (chamado.getStatus() == Status.RESOLVIDO) {
            chamado.setStatus(Status.EM_ANDAMENTO);
        }
        Mensagem mensagem = mensagens.save(
                new Mensagem(chamado, AutorMensagem.USUARIO, chamado.getNomeSolicitante(), texto.trim()));
        chamado.registrarAtividade();
        return paraResponse(mensagem);
    }

    // =====================================================================
    // Lado do SUPORTE (exige login)
    // =====================================================================

    @Transactional(readOnly = true)
    public List<ChamadoResumo> listar(Status status, Prioridade prioridade) {
        Sort maisRecentesPrimeiro = Sort.by(Sort.Direction.DESC, "atualizadoEm");
        List<Chamado> lista;
        if (status != null && prioridade != null) {
            lista = chamados.findByStatusAndPrioridade(status, prioridade, maisRecentesPrimeiro);
        } else if (status != null) {
            lista = chamados.findByStatus(status, maisRecentesPrimeiro);
        } else if (prioridade != null) {
            lista = chamados.findByPrioridade(prioridade, maisRecentesPrimeiro);
        } else {
            lista = chamados.findAll(maisRecentesPrimeiro);
        }
        return lista.stream().map(this::paraResumo).toList();
    }

    @Transactional(readOnly = true)
    public ChamadoDetalhe detalhar(Long id) {
        return montarDetalhe(buscar(id));
    }

    @Transactional
    public ChamadoDetalhe atualizarStatus(Long id, Status novoStatus) {
        Chamado chamado = buscar(id);
        chamado.setStatus(novoStatus);
        chamado.registrarAtividade();
        return montarDetalhe(chamado);
    }

    @Transactional
    public ChamadoDetalhe assumir(Long id, String username) {
        Chamado chamado = buscar(id);
        exigirNaoFechado(chamado);
        chamado.setAtendente(nomeDoUsuario(username));
        if (chamado.getStatus() == Status.ABERTO) {
            chamado.setStatus(Status.EM_ANDAMENTO);
        }
        chamado.registrarAtividade();
        return montarDetalhe(chamado);
    }

    @Transactional
    public MensagemResponse mensagemDoSuporte(Long id, String username, String texto) {
        Chamado chamado = buscar(id);
        exigirNaoFechado(chamado);
        String nome = nomeDoUsuario(username);
        // Responder pela primeira vez equivale a assumir o chamado.
        if (chamado.getAtendente() == null) {
            chamado.setAtendente(nome);
        }
        if (chamado.getStatus() == Status.ABERTO) {
            chamado.setStatus(Status.EM_ANDAMENTO);
        }
        Mensagem mensagem = mensagens.save(
                new Mensagem(chamado, AutorMensagem.SUPORTE, nome, texto.trim()));
        chamado.registrarAtividade();
        return paraResponse(mensagem);
    }

    // =====================================================================
    // Apoio
    // =====================================================================

    private Chamado buscar(Long id) {
        return chamados.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Chamado não encontrado."));
    }

    /**
     * Devolve o chamado só se o código bater. Para quem erra o número OU o código,
     * a resposta é a mesma, assim ninguém descobre quais números de chamado existem.
     */
    private Chamado buscarComCodigo(Long id, String codigoInformado) {
        Chamado chamado = chamados.findById(id)
                .orElseThrow(() -> new NaoEncontradoException(MSG_NAO_ENCONTRADO));
        if (!codigoConfere(chamado.getCodigoAcesso(), codigoInformado)) {
            throw new NaoEncontradoException(MSG_NAO_ENCONTRADO);
        }
        return chamado;
    }

    private void exigirNaoFechado(Chamado chamado) {
        if (chamado.getStatus() == Status.FECHADO) {
            throw new RegraNegocioException("Este chamado está fechado. Reabra-o alterando o status.");
        }
    }

    private String nomeDoUsuario(String username) {
        return usuarios.findByUsername(username)
                .map(UsuarioSuporte::getNome)
                .orElse(username);
    }

    private ChamadoDetalhe montarDetalhe(Chamado c) {
        List<MensagemResponse> historico = mensagens.findByChamadoIdOrderByCriadoEmAsc(c.getId())
                .stream().map(this::paraResponse).toList();
        return new ChamadoDetalhe(c.getId(), c.getTitulo(), c.getDescricao(),
                c.getNomeSolicitante(), c.getEmailSolicitante(), c.getStatus(), c.getPrioridade(),
                c.getAtendente(), c.getCriadoEm(), c.getAtualizadoEm(), historico);
    }

    private ChamadoResumo paraResumo(Chamado c) {
        return new ChamadoResumo(c.getId(), c.getTitulo(), c.getNomeSolicitante(), c.getStatus(),
                c.getPrioridade(), c.getAtendente(), c.getCriadoEm(), c.getAtualizadoEm());
    }

    private MensagemResponse paraResponse(Mensagem m) {
        return new MensagemResponse(m.getId(), m.getAutor(), m.getNomeAutor(), m.getTexto(), m.getCriadoEm());
    }

    private String gerarCodigo() {
        StringBuilder codigo = new StringBuilder(TAMANHO_CODIGO);
        for (int i = 0; i < TAMANHO_CODIGO; i++) {
            codigo.append(ALFABETO.charAt(random.nextInt(ALFABETO.length())));
        }
        return codigo.toString();
    }

    /** ABCD1234 vira ABCD-1234 (só para exibir). */
    private static String formatarCodigo(String codigo) {
        return codigo.substring(0, 4) + "-" + codigo.substring(4);
    }

    /** Aceita o código com ou sem hífen, em maiúsculas ou minúsculas. */
    private static boolean codigoConfere(String esperado, String informado) {
        if (informado == null) {
            return false;
        }
        String normalizado = informado.replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
        // Comparação em tempo constante, para não vazar informação pelo tempo de resposta.
        return MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8),
                normalizado.getBytes(StandardCharsets.UTF_8));
    }
}
