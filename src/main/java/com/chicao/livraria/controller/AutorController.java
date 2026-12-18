package com.chicao.livraria.controller;

import com.chicao.livraria.dto.AutorRequest;
import com.chicao.livraria.dto.AutorResponse;
import com.chicao.livraria.service.AutorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

// @RestController = @Controller + @ResponseBody em todos os métodos.
// O retorno de cada método NÃO é o nome de uma página HTML: é escrito direto no corpo da
// resposta, convertido para JSON pelo Jackson (HttpMessageConverter).
@RestController
// @RequestMapping na classe: prefixo comum de todas as rotas deste controller.
@RequestMapping("/api/autores")
public class AutorController {

    private final AutorService autorService;

    // Controller "magro": só traduz HTTP <-> chamada de service. Nenhuma regra de negócio aqui.
    public AutorController(AutorService autorService) {
        this.autorService = autorService;
    }

    // GET /api/autores -> 200 OK com a lista.
    @GetMapping
    public List<AutorResponse> listar() {
        return autorService.listar();
    }

    // @PathVariable: pega o pedaço {id} da URL e converte para Long.
    // "/api/autores/abc" falha na conversão -> MethodArgumentTypeMismatchException -> 400.
    @GetMapping("/{id}")
    public AutorResponse buscar(@PathVariable Long id) {
        return autorService.buscarPorId(id);
    }

    // POST /api/autores -> 201 Created + cabeçalho Location com a URL do novo recurso.
    @PostMapping
    // @RequestBody: o Jackson lê o JSON do corpo e monta um AutorRequest.
    // @Valid: ANTES de entrar no método, roda as validações do record (@NotBlank, @Email...).
    // Se algo falhar, o método nem executa: sai MethodArgumentNotValidException -> 400 no handler.
    public ResponseEntity<AutorResponse> criar(@Valid @RequestBody AutorRequest dados) {
        AutorResponse criado = autorService.criar(dados);
        return ResponseEntity.created(URI.create("/api/autores/" + criado.id())).body(criado);
    }

    // PUT /api/autores/{id}: substitui os dados do autor -> 200 OK.
    @PutMapping("/{id}")
    public AutorResponse atualizar(@PathVariable Long id, @Valid @RequestBody AutorRequest dados) {
        return autorService.atualizar(id, dados);
    }

    // DELETE /api/autores/{id} -> 204 No Content (deu certo, não há corpo para devolver).
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        autorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
