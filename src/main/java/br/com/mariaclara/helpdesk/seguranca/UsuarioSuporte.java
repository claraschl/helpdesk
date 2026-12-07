package br.com.mariaclara.helpdesk.seguranca;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Atendente do suporte (o único tipo de usuário com login).
 * A senha NUNCA é guardada em texto puro: só o hash BCrypt.
 */
@Entity
@Table(name = "usuarios_suporte")
public class UsuarioSuporte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false, length = 100)
    private String nome;

    /** Exigido pelo JPA/Hibernate. */
    protected UsuarioSuporte() {
    }

    public UsuarioSuporte(String username, String senhaHash, String nome) {
        this.username = username;
        this.senhaHash = senhaHash;
        this.nome = nome;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getSenhaHash() { return senhaHash; }
    public String getNome() { return nome; }
}
