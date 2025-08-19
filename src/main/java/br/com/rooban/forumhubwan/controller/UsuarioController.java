package br.com.rooban.forumhubwan.controller;


import br.com.rooban.forumhubwan.dto.DadosCadastroUsuario;
import br.com.rooban.forumhubwan.dto.DadosDetalhamentoUsuario;
import br.com.rooban.forumhubwan.infra.exception.ValidacaoException;
import br.com.rooban.forumhubwan.model.Usuario;
import br.com.rooban.forumhubwan.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;


@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping
    @Transactional
    public ResponseEntity<DadosDetalhamentoUsuario> cadastrar(@RequestBody @Valid DadosCadastroUsuario dados,
                                       UriComponentsBuilder uriBuilder) {
        if (usuarioRepository.findByLogin(dados.login()).isPresent()) {
            throw new ValidacaoException("Login já cadastrado. Por favor, escolha outro.");
        }

        Usuario usuario = new Usuario(dados.login(), passwordEncoder.encode(dados.senha()));
        usuarioRepository.save(usuario);

        var uri = uriBuilder.path("/usuarios/{id}").buildAndExpand(usuario.getId()).toUri();
        return ResponseEntity.created(uri).body(new DadosDetalhamentoUsuario(usuario));
    }

    @GetMapping("/perfil")
    public ResponseEntity<DadosDetalhamentoUsuario> detalhar(
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.notFound().build();
        }

        var usuario = usuarioRepository.findByLogin(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));

        return ResponseEntity.ok(new DadosDetalhamentoUsuario(usuario));
    }
}