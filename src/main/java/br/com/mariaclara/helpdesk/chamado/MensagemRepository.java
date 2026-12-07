package br.com.mariaclara.helpdesk.chamado;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {

    /** Todas as mensagens de um chamado, da mais antiga para a mais nova. */
    List<Mensagem> findByChamadoIdOrderByCriadoEmAsc(Long chamadoId);
}
