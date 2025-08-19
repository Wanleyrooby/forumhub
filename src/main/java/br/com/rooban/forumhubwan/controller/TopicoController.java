package br.com.rooban.forumhubwan.controller;


import br.com.rooban.forumhubwan.dto.DadosAtualizacaoTopico;
import br.com.rooban.forumhubwan.dto.DadosCadastroTopico;
import br.com.rooban.forumhubwan.dto.DadosDetalhamentoTopico;
import br.com.rooban.forumhubwan.dto.DadosListagemTopico;
import br.com.rooban.forumhubwan.model.Topico;
import br.com.rooban.forumhubwan.model.Usuario;
import br.com.rooban.forumhubwan.repository.TopicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> cadastrar(@RequestBody @Valid DadosCadastroTopico dados,
                                       UriComponentsBuilder uriBuilder) {
        if (topicoRepository.existsByTituloAndMensagem(dados.titulo(), dados.mensagem())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Tópico duplicado! Já existe um tópico com este título e mensagem.");
        }

        Topico novoTopico = new Topico(dados);
        topicoRepository.save(novoTopico);

        var uri = uriBuilder.path("/topicos/{id}")
                .buildAndExpand(novoTopico.getId())
                .toUri();

        return ResponseEntity.created(uri).body(novoTopico);
    }

    @GetMapping
    public ResponseEntity<Page<DadosListagemTopico>> listar(
            @PageableDefault(size = 10, sort = "dataCriacao") Pageable paginacao,
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) Integer ano) {

        Specification<Topico> filtros = criarFiltro(curso, ano);

        Page<DadosListagemTopico> pagina = topicoRepository.findAll(filtros, paginacao)
                .map(DadosListagemTopico::new);

        return ResponseEntity.ok(pagina);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadosDetalhamentoTopico> detalhar(@PathVariable Long id) {
        Topico topico = topicoRepository.findAtivoById(id)
                .orElseThrow(EntityNotFoundException::new);

        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DadosDetalhamentoTopico> atualizar(@PathVariable Long id,
                                                             @RequestBody @Valid DadosAtualizacaoTopico dados,
                                                             @AuthenticationPrincipal Usuario usuarioLogado) {

        Topico topico = topicoRepository.findAtivoById(id)
                .orElseThrow(EntityNotFoundException::new);

        validarAutoria(topico, usuarioLogado);

        topicoRepository.findByTituloAndMensagem(dados.titulo(), dados.mensagem())
                .ifPresent(duplicado -> {
                    if (!duplicado.getId().equals(id)) {
                        throw new ValidationException("Tópico duplicado! Já existe um tópico com este título e mensagem.");
                    }
                });

        topico.atualizarInformacoes(dados);
        return ResponseEntity.ok(new DadosDetalhamentoTopico(topico));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> excluir(@PathVariable Long id,
                                        @AuthenticationPrincipal Usuario usuarioLogado) {

        Topico topico = topicoRepository.findAtivoById(id)
                .orElseThrow(EntityNotFoundException::new);

        validarAutoria(topico, usuarioLogado);

        topico.excluir();
        return ResponseEntity.noContent().build();
    }

    // ================= Métodos auxiliares ================= //

    private Specification<Topico> criarFiltro(String curso, Integer ano) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(builder.isTrue(root.get("ativo")));

            if (curso != null && !curso.isBlank()) {
                predicates.add(builder.equal(root.get("curso"), curso));
            }

            if (ano != null) {
                predicates.add(builder.equal(
                        builder.function("YEAR", Integer.class, root.get("dataCriacao")), ano
                ));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private void validarAutoria(Topico topico, Usuario usuarioLogado) {
        if (!topico.getAutor().equalsIgnoreCase(usuarioLogado.getUsername())) {
            throw new AccessDeniedException("Acesso negado: você não é o autor deste tópico.");
        }
    }
}