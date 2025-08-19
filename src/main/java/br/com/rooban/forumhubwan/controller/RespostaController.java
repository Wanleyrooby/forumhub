package br.com.rooban.forumhubwan.controller;

import br.com.rooban.forumhubwan.dto.*;
import br.com.rooban.forumhubwan.infra.exception.ValidacaoException;
import br.com.rooban.forumhubwan.model.Resposta;
import br.com.rooban.forumhubwan.model.Usuario;
import br.com.rooban.forumhubwan.repository.RespostaRepository;
import br.com.rooban.forumhubwan.repository.TopicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/topicos/{idTopico}/respostas")
public class RespostaController {

    @Autowired
    private RespostaRepository respostaRepository;

    @Autowired
    private TopicoRepository topicoRepository;


    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoResposta> criar(
            @PathVariable Long idTopico,
            @RequestBody @Valid DadosCadastroResposta dados,
            @AuthenticationPrincipal Usuario usuario,
            UriComponentsBuilder uriBuilder) {

        var topico = topicoRepository.findById(idTopico)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado com id: " + idTopico));

        var resposta = new Resposta(null, dados.mensagem(), topico, LocalDateTime.now(), usuario, false);
        respostaRepository.save(resposta);

        var uri = uriBuilder.path("/topicos/{idTopico}/respostas/{idResposta}")
                .buildAndExpand(idTopico, resposta.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new DadosDetalhamentoResposta(resposta));
    }

    @GetMapping
    public ResponseEntity<List<DadosListagemResposta>> listar(@PathVariable Long idTopico) {
        if (!topicoRepository.existsById(idTopico)) {
            throw new EntityNotFoundException("Tópico não encontrado com id: " + idTopico);
        }

        var respostas = respostaRepository.findByTopicoId(idTopico).stream()
                .map(DadosListagemResposta::new)
                .toList();

        return ResponseEntity.ok(respostas);
    }

    @PutMapping("/{idResposta}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoResposta> atualizar(
            @PathVariable Long idTopico,
            @PathVariable Long idResposta,
            @RequestBody @Valid DadosAtualizacaoResposta dados,
            @AuthenticationPrincipal Usuario usuario) {

        var resposta = respostaRepository.findById(idResposta)
                .orElseThrow(() -> new EntityNotFoundException("Resposta não encontrada com id: " + idResposta));

        if (!resposta.getTopico().getId().equals(idTopico)) {
            throw new ValidacaoException("A resposta informada não está vinculada a este tópico.");
        }

        if (!resposta.getAutor().equals(usuario)) {
            throw new ValidacaoException("Somente o autor original pode modificar esta resposta.");
        }

        resposta.atualizarInformacoes(dados.mensagem());
        return ResponseEntity.ok(new DadosDetalhamentoResposta(resposta));
    }

    @DeleteMapping("/{idResposta}")
    @Transactional
    public ResponseEntity<Void> excluir(
            @PathVariable Long idTopico,
            @PathVariable Long idResposta,
            @AuthenticationPrincipal Usuario usuario) {

        var resposta = respostaRepository.findById(idResposta)
                .orElseThrow(() -> new EntityNotFoundException("Resposta não encontrada com id: " + idResposta));

        if (!resposta.getTopico().getId().equals(idTopico)) {
            throw new ValidacaoException("A resposta selecionada não pertence ao tópico informado.");
        }

        var autorTopico = resposta.getTopico().getAutor();
        if (!resposta.getAutor().equals(usuario) && !autorTopico.equals(usuario.getUsername())) {
            throw new ValidacaoException("Exclusão permitida apenas ao autor da resposta ou ao criador do tópico.");
        }

        respostaRepository.delete(resposta);
        return ResponseEntity.noContent().build();
    }
}
