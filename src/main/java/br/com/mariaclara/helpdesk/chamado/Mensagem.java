package br.com.mariaclara.helpdesk.chamado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Uma mensagem do chat de um chamado. Muitas mensagens pertencem a um chamado
 * (relacionamento N para 1), o que no banco vira a chave estrangeira "chamado_id".
 */
@Entity
@Table(name = "mensagens")
public class Mensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chamado_id")
    private Chamado chamado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AutorMensagem autor;

    @Column(nullable = false, length = 100)
    private String nomeAutor;

    @Column(nullable = false, length = 2000)
    private String texto;

    @Column(nullable = false)
    private Instant criadoEm = Instant.now();

    /** Exigido pelo JPA/Hibernate. */
    protected Mensagem() {
    }

    public Mensagem(Chamado chamado, AutorMensagem autor, String nomeAutor, String texto) {
        this.chamado = chamado;
        this.autor = autor;
        this.nomeAutor = nomeAutor;
        this.texto = texto;
    }

    public Long getId() { return id; }
    public Chamado getChamado() { return chamado; }
    public AutorMensagem getAutor() { return autor; }
    public String getNomeAutor() { return nomeAutor; }
    public String getTexto() { return texto; }
    public Instant getCriadoEm() { return criadoEm; }
}
