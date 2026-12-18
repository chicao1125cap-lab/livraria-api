package com.chicao.livraria.dto;

import com.chicao.livraria.model.Autor;

// DTO de SAÍDA: o que a API devolve. Nunca devolvemos a entidade direto porque:
//  1) Autor -> livros -> autor -> livros... o Jackson entraria em loop infinito;
//  2) acessar uma coleção LAZY fora da transação lança LazyInitializationException;
//  3) qualquer campo novo na entidade vazaria para o cliente sem você perceber.
public record AutorResponse(Long id, String nome, String email, int quantidadeLivros) {

    // "Método fábrica": concentra a conversão entidade -> DTO em um único lugar.
    // Precisa ser chamado DENTRO de uma transação, porque getLivros() é LAZY.
    public static AutorResponse de(Autor autor) {
        return new AutorResponse(
                autor.getId(),
                autor.getNome(),
                autor.getEmail(),
                autor.getLivros().size()
        );
    }
}
