package br.com.mariaclara.helpdesk.chamado;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório: o Spring gera o SQL a partir do nome dos métodos.
 * Ex.: findByStatus vira "SELECT * FROM chamados WHERE status = ?".
 */
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    List<Chamado> findByStatus(Status status, Sort ordem);

    List<Chamado> findByPrioridade(Prioridade prioridade, Sort ordem);

    List<Chamado> findByStatusAndPrioridade(Status status, Prioridade prioridade, Sort ordem);
}
