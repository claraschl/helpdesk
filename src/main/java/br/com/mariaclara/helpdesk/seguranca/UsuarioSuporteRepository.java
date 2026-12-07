package br.com.mariaclara.helpdesk.seguranca;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioSuporteRepository extends JpaRepository<UsuarioSuporte, Long> {

    Optional<UsuarioSuporte> findByUsername(String username);
}
