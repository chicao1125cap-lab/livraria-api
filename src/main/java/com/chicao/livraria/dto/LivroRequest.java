package com.chicao.livraria.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// JSON de entrada para criar/atualizar um livro.
// O autor vem só pelo ID: o service busca o Autor no banco e liga os dois.
public record LivroRequest(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 150, message = "O título deve ter no máximo 150 caracteres")
        String titulo,

        @NotBlank(message = "O ISBN é obrigatório")
        // @Pattern: valida com expressão regular. Aceita dígitos e hífens, de 10 a 17 caracteres
        // (ISBN-10 ou ISBN-13, com ou sem hífens). Não confere o dígito verificador.
        @Pattern(regexp = "^[0-9-]{10,17}$", message = "ISBN deve ter de 10 a 17 caracteres, só dígitos e hífens")
        String isbn,

        // @NotNull: para tipos que não são texto (Integer, Long...). @NotBlank não funciona aqui.
        // Usamos Integer (e não int) justamente para conseguir receber null e rejeitar com mensagem clara;
        // com int, um campo ausente viraria 0 silenciosamente.
        @NotNull(message = "O ano de publicação é obrigatório")
        @Min(value = 1450, message = "Ano de publicação inválido (antes da imprensa)")
        @Max(value = 2100, message = "Ano de publicação inválido")
        Integer anoPublicacao,

        @NotNull(message = "O número de páginas é obrigatório")
        // @Positive: maior que zero.
        @Positive(message = "O número de páginas deve ser maior que zero")
        Integer paginas,

        @NotNull(message = "O autorId é obrigatório")
        Long autorId
) {
}
