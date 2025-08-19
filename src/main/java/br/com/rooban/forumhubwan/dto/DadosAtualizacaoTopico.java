package br.com.rooban.forumhubwan.dto;

import br.com.rooban.forumhubwan.model.StatusTopico;

public record DadosAtualizacaoTopico(
        String titulo,
        String mensagem,
        StatusTopico status) {
}
