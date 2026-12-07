package br.com.mariaclara.helpdesk.erro;

/** Lançada quando o recurso não existe (ou quando o código de acesso não confere). Vira HTTP 404. */
public class NaoEncontradoException extends RuntimeException {

    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
