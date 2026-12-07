package br.com.mariaclara.helpdesk.chamado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Entidade: cada objeto Chamado vira uma linha na tabela "chamados".
 *
 * O solicitante NÃO tem conta no sistema. Ele se identifica pelo número do chamado
 * (id) junto com o "codigoAcesso", um código secreto gerado na abertura.
 */
@Entity
@Table(name = "chamados")
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nomeSolicitante;

    @Column(nullable = false, length = 150)
    private String emailSolicitante;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.ABERTO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridade prioridade;

    /** Código secreto que o solicitante usa para acompanhar o chamado. Nunca é listado para o suporte. */
    @Column(nullable = false, length = 16)
    private String codigoAcesso;

    /** Nome de quem está atendendo (vazio enquanto ninguém assumiu). */
    @Column(length = 100)
    private String atendente;

    @Column(nullable = false)
    private Instant criadoEm = Instant.now();

    @Column(nullable = false)
    private Instant atualizadoEm = Instant.now();

    /** Exigido pelo JPA/Hibernate. */
    protected Chamado() {
    }

    public Chamado(String nomeSolicitante, String emailSolicitante, String titulo,
                   String descricao, Prioridade prioridade, String codigoAcesso) {
        this.nomeSolicitante = nomeSolicitante;
        this.emailSolicitante = emailSolicitante;
        this.titulo = titulo;
        this.descricao = descricao;
        this.prioridade = prioridade;
        this.codigoAcesso = codigoAcesso;
    }

    /** Marca que algo aconteceu agora (usado para ordenar a fila por atividade recente). */
    public void registrarAtividade() {
        this.atualizadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public String getNomeSolicitante() { return nomeSolicitante; }
    public String getEmailSolicitante() { return emailSolicitante; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public Status getStatus() { return status; }
    public Prioridade getPrioridade() { return prioridade; }
    public String getCodigoAcesso() { return codigoAcesso; }
    public String getAtendente() { return atendente; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getAtualizadoEm() { return atualizadoEm; }

    public void setStatus(Status status) { this.status = status; }
    public void setAtendente(String atendente) { this.atendente = atendente; }
}
