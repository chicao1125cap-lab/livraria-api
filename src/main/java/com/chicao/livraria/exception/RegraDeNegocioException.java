package com.chicao.livraria.exception;

// Violação de regra de negócio (ISBN repetido, apagar autor que tem livros...) -> HTTP 409 Conflict.
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
