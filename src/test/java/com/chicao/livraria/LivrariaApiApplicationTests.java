package com.chicao.livraria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste de integração: sobe o contexto Spring inteiro (com H2 e data.sql) e faz requisições
// HTTP simuladas com MockMvc, sem abrir porta de verdade. Rode com: mvn test
@SpringBootTest
@AutoConfigureMockMvc
// Recria o contexto (e o banco) depois desta classe, para não sujar outros testes.
@DirtiesContext
class LivrariaApiApplicationTests {

    // Em testes, injeção no atributo é aceitável: o JUnit cria a classe, não o seu código.
    @Autowired
    private MockMvc mvc;

    @Test
    void listaLivrosDoDataSql() throws Exception {
        mvc.perform(get("/api/livros"))
                .andExpect(status().isOk())
                // >= 3 porque outro teste pode ter inserido um livro antes (o banco é compartilhado na classe).
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)));
    }

    @Test
    void filtraPorTituloComRequestParam() throws Exception {
        mvc.perform(get("/api/livros").param("titulo", "casmurro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$[0].autorNome").value("Machado de Assis"));
    }

    @Test
    void criaLivroRetorna201ComLocation() throws Exception {
        String json = """
                {"titulo":"A Paixão Segundo G.H.","isbn":"978-8532508123",
                 "anoPublicacao":1964,"paginas":176,"autorId":2}
                """;
        mvc.perform(post("/api/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.autorNome").value("Clarice Lispector"));
    }

    @Test
    void validacaoRetorna400ComCampos() throws Exception {
        String json = """
                {"titulo":"","isbn":"abc","paginas":-5}
                """;
        mvc.perform(post("/api/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.isbn").exists())
                .andExpect(jsonPath("$.campos.anoPublicacao").exists())
                .andExpect(jsonPath("$.campos.paginas").exists())
                .andExpect(jsonPath("$.campos.autorId").exists());
    }

    @Test
    void emailInvalidoRetorna400() throws Exception {
        mvc.perform(post("/api/autores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Fulano\",\"email\":\"nao-e-email\"}"))
                .andExpect(status().isBadRequest())
                // Só checa a presença: comparar texto com acento depende do charset da resposta simulada.
                .andExpect(jsonPath("$.campos.email").exists());
    }

    @Test
    void livroInexistenteRetorna404() throws Exception {
        mvc.perform(get("/api/livros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("999")));
    }

    @Test
    void naoExcluiAutorComLivros() throws Exception {
        mvc.perform(delete("/api/autores/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void isbnDuplicadoRetorna409() throws Exception {
        String json = """
                {"titulo":"Cópia","isbn":"978-8535910663","anoPublicacao":2000,"paginas":10,"autorId":1}
                """;
        mvc.perform(post("/api/livros").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }
}
