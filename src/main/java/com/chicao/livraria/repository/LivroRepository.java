package com.chicao.livraria.repository;

import com.chicao.livraria.model.Livro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

// @Repository + JpaRepository: mesma ideia explicada em AutorRepository.
@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {

    // Query Method com palavras-chave:
    //  Containing  -> LIKE %valor%
    //  IgnoreCase  -> compara com UPPER() dos dois lados
    // Resultado: SELECT * FROM livros WHERE UPPER(titulo) LIKE UPPER('%valor%')
    List<Livro> findByTituloContainingIgnoreCase(String titulo);

    // Navega pela relação: "Autor" (campo autor) + "Id" (campo id do Autor)
    // -> SELECT * FROM livros WHERE autor_id = ?
    List<Livro> findByAutorId(Long autorId);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByAutorId(Long autorId);

    // Quando o nome do método ficaria gigante, escreve-se a consulta em JPQL com @Query.
    // JPQL usa nomes de CLASSES e CAMPOS Java (Livro, l.autor), não de tabelas/colunas.
    // "JOIN FETCH" traz o autor no MESMO SELECT, evitando o problema N+1
    // (1 consulta para os livros + 1 consulta extra para o autor de CADA livro).
    @Query("SELECT l FROM Livro l JOIN FETCH l.autor ORDER BY l.titulo")
    List<Livro> findAllComAutor();
}
