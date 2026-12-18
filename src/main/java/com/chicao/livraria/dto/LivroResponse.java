package com.chicao.livraria.dto;

import com.chicao.livraria.model.Livro;

// JSON de saída de um livro. O autor vem "achatado" (id + nome), sem aninhar a entidade inteira.
public record LivroResponse(
        Long id,
        String titulo,
        String isbn,
        Integer anoPublicacao,
        Integer paginas,
        Long autorId,
        String autorNome
) {

    // getAutor() é LAZY: getNome() dispara um SELECT se o autor ainda não estiver carregado.
    // Por isso a conversão acontece dentro do service, com a transação aberta.
    public static LivroResponse de(Livro livro) {
        return new LivroResponse(
                livro.getId(),
                livro.getTitulo(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getPaginas(),
                livro.getAutor().getId(),
                livro.getAutor().getNome()
        );
    }
}
