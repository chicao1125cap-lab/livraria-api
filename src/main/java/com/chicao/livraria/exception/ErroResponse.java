package com.chicao.livraria.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Formato ÚNICO de erro da API. O front-end sempre sabe o que vai receber, seja 400, 404 ou 500.
// "campos" só vem preenchido em erros de validação: { "titulo": "O título é obrigatório" }.
public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        Map<String, String> campos
) {

    public static ErroResponse de(int status, String erro, String mensagem, String caminho) {
        return new ErroResponse(LocalDateTime.now(), status, erro, mensagem, caminho, Map.of());
    }
}
