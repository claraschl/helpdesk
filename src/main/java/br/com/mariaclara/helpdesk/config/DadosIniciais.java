package br.com.mariaclara.helpdesk.config;

import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.ChamadoCriadoResponse;
import br.com.mariaclara.helpdesk.chamado.ChamadoDtos.NovoChamadoRequest;
import br.com.mariaclara.helpdesk.chamado.ChamadoRepository;
import br.com.mariaclara.helpdesk.chamado.ChamadoService;
import br.com.mariaclara.helpdesk.chamado.Prioridade;
import br.com.mariaclara.helpdesk.chamado.Status;
import br.com.mariaclara.helpdesk.seguranca.UsuarioSuporte;
import br.com.mariaclara.helpdesk.seguranca.UsuarioSuporteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Roda uma vez quando o sistema liga. Como o banco H2 está vazio a cada início,
 * aqui criamos o usuário do suporte e (opcionalmente) alguns chamados de exemplo.
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final UsuarioSuporteRepository usuarios;
    private final ChamadoRepository chamados;
    private final ChamadoService service;
    private final PasswordEncoder encoder;

    private final String usuario;
    private final String senha;
    private final String nome;
    private final boolean dadosDemo;

    public DadosIniciais(UsuarioSuporteRepository usuarios, ChamadoRepository chamados,
                         ChamadoService service, PasswordEncoder encoder,
                         @Value("${helpdesk.suporte.usuario}") String usuario,
                         @Value("${helpdesk.suporte.senha}") String senha,
                         @Value("${helpdesk.suporte.nome}") String nome,
                         @Value("${helpdesk.dados-demo:false}") boolean dadosDemo) {
        this.usuarios = usuarios;
        this.chamados = chamados;
        this.service = service;
        this.encoder = encoder;
        this.usuario = usuario;
        this.senha = senha;
        this.nome = nome;
        this.dadosDemo = dadosDemo;
    }

    @Override
    public void run(String... args) {
        if (usuarios.findByUsername(usuario).isEmpty()) {
            usuarios.save(new UsuarioSuporte(usuario, encoder.encode(senha), nome));
            log.info("Usuário do suporte criado: '{}'", usuario);
        }
        if (dadosDemo && chamados.count() == 0) {
            criarChamadosDeExemplo();
        }
    }

    private void criarChamadosDeExemplo() {
        // 1) Em andamento, com conversa
        ChamadoCriadoResponse c1 = service.criar(new NovoChamadoRequest(
                "Carlos Silva", "carlos@exemplo.com", "Impressora do setor 3 não imprime",
                "Desde cedo a impressora do setor 3 mostra erro de papel, mas há papel na bandeja.",
                Prioridade.ALTA));
        service.mensagemDoSuporte(c1.id(), usuario,
                "Olá, Carlos! Já estou verificando. Você consegue me dizer o modelo da impressora?");
        service.mensagemDoUsuario(c1.id(), c1.codigoAcesso(),
                "É uma HP LaserJet, modelo 1020. Aparece uma luz laranja piscando.");

        // 2) Aberto, sem ninguém atendendo
        ChamadoCriadoResponse c2 = service.criar(new NovoChamadoRequest(
                "Ana Souza", "ana@exemplo.com", "Esqueci a senha do e-mail",
                "Preciso redefinir o acesso ao meu e-mail corporativo.", Prioridade.BAIXA));

        // 3) Crítico, já assumido
        ChamadoCriadoResponse c3 = service.criar(new NovoChamadoRequest(
                "Marcos Lima", "marcos@exemplo.com", "Sistema fora do ar para todo o setor",
                "Ninguém do financeiro consegue acessar o sistema desde as 9h.", Prioridade.CRITICA));
        service.assumir(c3.id(), usuario);
        service.mensagemDoSuporte(c3.id(), usuario,
                "Marcos, identifiquei a falha no servidor e já estou trabalhando na correção.");

        // 4) Resolvido
        ChamadoCriadoResponse c4 = service.criar(new NovoChamadoRequest(
                "Paula Rocha", "paula@exemplo.com", "Wi-Fi caindo na sala de reuniões",
                "A conexão cai a cada poucos minutos durante as reuniões.", Prioridade.MEDIA));
        service.mensagemDoSuporte(c4.id(), usuario, "Reiniciei o roteador da sala e atualizei o firmware.");
        service.atualizarStatus(c4.id(), Status.RESOLVIDO);

        log.info("Chamados de exemplo criados. Códigos de acesso (para testar a página do usuário):");
        log.info("  Chamado #{}  código {}", c1.id(), c1.codigoAcesso());
        log.info("  Chamado #{}  código {}", c2.id(), c2.codigoAcesso());
        log.info("  Chamado #{}  código {}", c3.id(), c3.codigoAcesso());
        log.info("  Chamado #{}  código {}", c4.id(), c4.codigoAcesso());
    }
}
