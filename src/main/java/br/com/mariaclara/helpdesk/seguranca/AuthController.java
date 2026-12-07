package br.com.mariaclara.helpdesk.seguranca;

import br.com.mariaclara.helpdesk.erro.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login e logout do suporte.
 *   POST /api/auth/login   confere usuário e senha e cria a sessão
 *   POST /api/auth/logout  encerra a sessão
 *   GET  /api/auth/me      diz quem está logado (401 se ninguém)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(
            @NotBlank(message = "Informe o usuário.") String usuario,
            @NotBlank(message = "Informe a senha.") String senha) {
    }

    public record UsuarioLogado(String usuario, String nome) {
    }

    private final AuthenticationManager authenticationManager;
    private final UsuarioSuporteRepository usuarios;
    private final SecurityContextRepository repositorioDeContexto = new HttpSessionSecurityContextRepository();

    public AuthController(AuthenticationManager authenticationManager, UsuarioSuporteRepository usuarios) {
        this.authenticationManager = authenticationManager;
        this.usuarios = usuarios;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest requisicao,
                                   HttpServletRequest request, HttpServletResponse response) {
        try {
            // Confere a senha (o BCrypt compara o hash guardado no banco).
            Authentication autenticacao = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requisicao.usuario(), requisicao.senha()));

            // Se já havia uma sessão, troca o id dela (protege contra "session fixation").
            if (request.getSession(false) != null) {
                request.changeSessionId();
            }

            // Guarda o login na sessão: é isso que "mantém logado" nas próximas requisições.
            SecurityContext contexto = SecurityContextHolder.createEmptyContext();
            contexto.setAuthentication(autenticacao);
            SecurityContextHolder.setContext(contexto);
            repositorioDeContexto.saveContext(contexto, request, response);

            return ResponseEntity.ok(usuarioLogado(autenticacao.getName()));
        } catch (AuthenticationException e) {
            // Mesma mensagem para usuário inexistente e senha errada, de propósito.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErroResponse("Usuário ou senha inválidos.", null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public UsuarioLogado quemSouEu(Authentication autenticacao) {
        return usuarioLogado(autenticacao.getName());
    }

    private UsuarioLogado usuarioLogado(String username) {
        String nome = usuarios.findByUsername(username)
                .map(UsuarioSuporte::getNome)
                .orElse(username);
        return new UsuarioLogado(username, nome);
    }
}
