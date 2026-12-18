package com.chicao.livraria.repository;

import com.chicao.livraria.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// @Repository: marca a interface como componente de acesso a dados. Além de registrar o bean,
// ativa a TRADUÇÃO DE EXCEÇÕES: erros específicos do Hibernate/JDBC viram a hierarquia
// DataAccessException do Spring (ex.: DataIntegrityViolationException), independente do banco.
// Observação: para interfaces que estendem JpaRepository ela é opcional (o Spring Data já
// detecta), mas fica aqui por clareza e por ser requisito do estudo.
@Repository
// JpaRepository<Autor, Long>: entidade gerenciada e tipo do @Id.
// Não existe classe implementando esta interface no projeto: na inicialização o Spring Data
// cria um PROXY dinâmico (baseado em SimpleJpaRepository) com save, findById, findAll,
// deleteById, existsById, count... prontos.
public interface AutorRepository extends JpaRepository<Autor, Long> {

    // Query Method: o Spring Data LÊ O NOME do método e monta a consulta sozinho.
    // "existsBy" + "Email" -> SELECT COUNT(*) > 0 FROM autores WHERE email = ?
    boolean existsByEmail(String email);

    // Usado no update: "existe OUTRO autor (id diferente) com este e-mail?"
    // -> ... WHERE email = ? AND id <> ?
    boolean existsByEmailAndIdNot(String email, Long id);
}
