package com.chicao.livraria.controller;

import com.chicao.livraria.dto.LivroRequest;
import com.chicao.livraria.dto.LivroResponse;
import com.chicao.livraria.service.LivroService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

// @RestController + @RequestMapping: mesmas ideias explicadas em AutorController.
@RestController
@RequestMapping("/api/livros")
public class LivroController {

    private final LivroService livroService;

    public LivroController(LivroService livroService) {
        this.livroService = livroService;
    }

    // GET /api/livros                 -> todos
    // GET /api/livros?titulo=casmurro -> busca por parte do título
    // GET /api/livros?autorId=1       -> livros de um autor
    @GetMapping
    public List<LivroResponse> listar(
            // @RequestParam: lê parâmetros da query string (depois do "?").
            // required = false: o parâmetro pode faltar; nesse caso chega null.
            // (O padrão é required = true, que devolveria 400 se ele não viesse.)
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) Long autorId) {
        return livroService.listar(titulo, autorId);
    }

    // GET /api/livros/{id}: @PathVariable extrai o id da URL.
    @GetMapping("/{id}")
    public LivroResponse buscar(@PathVariable Long id) {
        return livroService.buscarPorId(id);
    }

    // POST: @Valid + @RequestBody validam o JSON antes de chamar o service. Responde 201 + Location.
    @PostMapping
    public ResponseEntity<LivroResponse> criar(@Valid @RequestBody LivroRequest dados) {
        LivroResponse criado = livroService.criar(dados);
        return ResponseEntity.created(URI.create("/api/livros/" + criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public LivroResponse atualizar(@PathVariable Long id, @Valid @RequestBody LivroRequest dados) {
        return livroService.atualizar(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        livroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
