package com.chicao.livraria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

// @Entity: diz ao Hibernate "esta classe representa uma tabela". Ele passa a gerenciar o ciclo
// de vida dos objetos (novo -> gerenciado -> removido) e a gerar INSERT/UPDATE/DELETE sozinho.
// Exige um construtor sem argumentos (o Hibernate instancia via reflexão antes de preencher campos).
@Entity
// @Table: define o nome da tabela. Sem ela, o nome seria o da classe ("autor").
@Table(name = "autores")
public class Autor {

    // @Id: este campo é a chave primária. É por ele que o Hibernate identifica a linha
    // (no find por id, no UPDATE ... WHERE id = ?, no cache de primeiro nível).
    @Id
    // @GeneratedValue(IDENTITY): quem gera o valor é o banco (coluna auto-incremento).
    // Consequência: o Hibernate precisa executar o INSERT na hora do save() para descobrir o id.
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @Column: personaliza a coluna. nullable=false vira NOT NULL no DDL; length vira VARCHAR(120).
    // Atenção: isso é regra do BANCO (última barreira). A validação amigável fica no DTO.
    @Column(nullable = false, length = 120)
    private String nome;

    // unique=true cria uma constraint UNIQUE: o banco recusa dois autores com o mesmo e-mail.
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // @OneToMany: um autor tem muitos livros. Lado "inverso" da relação.
    // mappedBy = "autor": quem manda na chave estrangeira é o campo "autor" da classe Livro.
    // Aqui NÃO existe coluna; a lista é montada com SELECT * FROM livros WHERE autor_id = ?.
    // O padrão do @OneToMany é LAZY: a lista só é buscada quando você a acessa pela primeira vez.
    @OneToMany(mappedBy = "autor")
    private List<Livro> livros = new ArrayList<>();

    // Construtor vazio exigido pela especificação JPA. "protected" evita uso acidental no código.
    protected Autor() {
    }

    public Autor(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    // Método de negócio em vez de setters soltos: deixa explícito o que pode mudar.
    public void atualizar(String nome, String email) {
        this.nome = nome;
        this.email = email;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public List<Livro> getLivros() { return livros; }
}
