package com.chicao.livraria.service;

import com.chicao.livraria.dto.LivroRequest;
import com.chicao.livraria.dto.LivroResponse;
import com.chicao.livraria.exception.RecursoNaoEncontradoException;
import com.chicao.livraria.exception.RegraDeNegocioException;
import com.chicao.livraria.model.Autor;
import com.chicao.livraria.model.Livro;
import com.chicao.livraria.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service + @Transactional(readOnly = true) na classe: mesma estratégia do AutorService.
@Service
@Transactional(readOnly = true)
public class LivroService {

    private final LivroRepository livroRepository;
    // Um service pode depender de outro: reaproveita a regra "autor existe?" sem duplicar código.
    private final AutorService autorService;

    // Injeção via construtor (sem @Autowired).
    public LivroService(LivroRepository livroRepository, AutorService autorService) {
        this.livroRepository = livroRepository;
        this.autorService = autorService;
    }

    // Lista com filtros opcionais vindos de ?titulo=...&autorId=...
    public List<LivroResponse> listar(String titulo, Long autorId) {
        List<Livro> livros;
        if (titulo != null && !titulo.isBlank()) {
            livros = livroRepository.findByTituloContainingIgnoreCase(titulo);
        } else if (autorId != null) {
            autorService.buscarEntidade(autorId); // 404 se o autor não existir, em vez de lista vazia
            livros = livroRepository.findByAutorId(autorId);
        } else {
            livros = livroRepository.findAllComAutor(); // JOIN FETCH: 1 consulta só
        }
        // Conversão para DTO ainda DENTRO da transação: o acesso LAZY ao autor funciona.
        return livros.stream().map(LivroResponse::de).toList();
    }

    public LivroResponse buscarPorId(Long id) {
        return LivroResponse.de(buscarEntidade(id));
    }

    @Transactional
    public LivroResponse criar(LivroRequest dados) {
        if (livroRepository.existsByIsbn(dados.isbn())) {
            throw new RegraDeNegocioException("Já existe um livro com o ISBN " + dados.isbn());
        }
        Autor autor = autorService.buscarEntidade(dados.autorId());
        Livro livro = new Livro(dados.titulo(), dados.isbn(), dados.anoPublicacao(), dados.paginas(), autor);
        return LivroResponse.de(livroRepository.save(livro));
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest dados) {
        Livro livro = buscarEntidade(id);
        if (livroRepository.existsByIsbnAndIdNot(dados.isbn(), id)) {
            throw new RegraDeNegocioException("Já existe outro livro com o ISBN " + dados.isbn());
        }
        Autor autor = autorService.buscarEntidade(dados.autorId());
        // Entidade gerenciada: o UPDATE sai no commit (dirty checking), sem save().
        livro.atualizar(dados.titulo(), dados.isbn(), dados.anoPublicacao(), dados.paginas(), autor);
        return LivroResponse.de(livro);
    }

    @Transactional
    public void excluir(Long id) {
        livroRepository.delete(buscarEntidade(id));
    }

    private Livro buscarEntidade(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Livro com id " + id + " não encontrado"));
    }
}
