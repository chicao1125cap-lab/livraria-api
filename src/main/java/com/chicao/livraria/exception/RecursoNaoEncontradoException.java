package com.chicao.livraria.exception;

// Exceção de negócio para "não achei o que você pediu" -> vira HTTP 404 no GlobalExceptionHandler.
// Estende RuntimeException (não checada): não obriga "throws" em toda assinatura e, por padrão,
// faz o @Transactional dar ROLLBACK (exceções checadas NÃO causam rollback por padrão).
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
