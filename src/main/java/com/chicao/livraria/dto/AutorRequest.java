package com.chicao.livraria.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// DTO (Data Transfer Object): o "formato do JSON" que a API aceita. Separa o contrato público
// da entidade JPA, então o cliente não consegue mandar um "id" ou mexer na lista de livros.
//
// record (Java 16+): classe imutável em uma linha. O compilador gera construtor, getters
// (nome(), email()), equals, hashCode e toString. O Jackson sabe desserializar records
// usando o construtor canônico.
//
// As anotações de validação só são VERIFICADAS quando o controller usa @Valid.
public record AutorRequest(

        // @NotBlank: não pode ser null, "" nem só espaços. (Só serve para String.)
        @NotBlank(message = "O nome é obrigatório")
        // @Size: limita o tamanho. Alinha com o length = 120 da coluna no banco.
        @Size(min = 2, max = 120, message = "O nome deve ter entre 2 e 120 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        // @Email: confere o formato (algo@dominio). Não verifica se o e-mail existe de verdade.
        @Email(message = "E-mail em formato inválido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email
) {
}
