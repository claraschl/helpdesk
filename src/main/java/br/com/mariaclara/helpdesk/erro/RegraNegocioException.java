package br.com.mariaclara.helpdesk.erro;

/** Lançada quando o pedido é válido, mas viola uma regra do sistema (ex.: escrever em chamado fechado). Vira HTTP 409. */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
