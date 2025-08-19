package br.com.rooban.forumhubwan.repository;

import br.com.rooban.forumhubwan.model.Resposta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RespostaRepository extends JpaRepository<Resposta, Long> {

    List<Resposta> findByTopicoId(Long idTopico);
}
