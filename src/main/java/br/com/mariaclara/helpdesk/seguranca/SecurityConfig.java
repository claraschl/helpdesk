package br.com.mariaclara.helpdesk.seguranca;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

/**
 * Regras de acesso do sistema:
 *  - Público (sem login): a página do usuário e a API /api/chamados/** (protegida pelo código de acesso).
 *  - Suporte (com login):  /api/suporte/** e /api/auth/me.
 *
 * O login usa sessão: ao entrar, o servidor cria uma sessão e entrega um cookie ao navegador.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
                // Sem CSRF porque o cookie de sessão é SameSite=Lax (veja application.properties):
                // o navegador não envia o cookie em POST/PATCH vindos de outros sites.
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(regras -> regras
                        // AntPathRequestMatcher explícito evita um conflito conhecido com o console do H2.
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/api/suporte/**")).hasRole("SUPORTE")
                        .requestMatchers(AntPathRequestMatcher.antMatcher("/api/auth/me")).hasRole("SUPORTE")
                        .anyRequest().permitAll())
                // Para a API, quem não está logado recebe 401 (e não um redirecionamento para tela de login).
                .exceptionHandling(erros -> erros
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                // Permite o console do H2 (usa frames) em desenvolvimento.
                .headers(cabecalhos -> cabecalhos.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Ensina o Spring Security a buscar o atendente no banco. */
    @Bean
    public UserDetailsService userDetailsService(UsuarioSuporteRepository usuarios) {
        return username -> usuarios.findByUsername(username)
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getSenhaHash())
                        .roles("SUPORTE")
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracao) throws Exception {
        return configuracao.getAuthenticationManager();
    }
}
