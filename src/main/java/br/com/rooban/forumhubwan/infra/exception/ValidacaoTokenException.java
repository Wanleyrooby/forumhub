package br.com.rooban.forumhubwan.infra.exception;

public class ValidacaoTokenException extends RuntimeException {
    public ValidacaoTokenException(String message) {
        super(message);
    }
}
