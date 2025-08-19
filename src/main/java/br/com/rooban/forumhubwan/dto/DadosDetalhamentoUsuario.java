package br.com.rooban.forumhubwan.dto;

import br.com.rooban.forumhubwan.model.Usuario;

public record DadosDetalhamentoUsuario(
        Long id,
        String login) {

    public DadosDetalhamentoUsuario(Usuario usuario) {
        this(usuario.getId(), usuario.getLogin());
    }
}
