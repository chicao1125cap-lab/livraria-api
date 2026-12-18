package com.chicao.livraria.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// @Entity + @Table: classe mapeada para a tabela "livros" (detalhes explicados em Autor.java).
@Entity
@Table(name = "livros")
public class Livro {

    // Chave primária gerada pelo banco (auto-incremento).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    // ISBN é único no mundo, então também é único na tabela.
    @Column(nullable = false, unique = true, length = 17)
    private String isbn;

    // name = "ano_publicacao": sem isso o Hibernate já converteria camelCase para snake_case,
    // mas deixar explícito ajuda a ligar o código ao SQL que você vê no console do H2.
    @Column(name = "ano_publicacao", nullable = false)
    private Integer anoPublicacao;

    @Column(nullable = false)
    private Integer paginas;

    // @ManyToOne: muitos livros pertencem a um autor. Este é o lado "dono" da relação:
    // é aqui que fica a chave estrangeira no banco.
    // fetch = LAZY: ao carregar um livro, o autor NÃO é buscado na hora; o Hibernate coloca um
    // "proxy" no lugar e só faz o SELECT quando você chama livro.getAutor().getNome().
    // (O padrão do @ManyToOne é EAGER, que carrega sempre e costuma gerar consultas desnecessárias.)
    // optional = false: todo livro precisa de um autor.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn: nome da coluna de chave estrangeira -> livros.autor_id REFERENCES autores(id).
    @JoinColumn(name = "autor_id", nullable = false)
    private Autor autor;

    protected Livro() {
    }

    public Livro(String titulo, String isbn, Integer anoPublicacao, Integer paginas, Autor autor) {
        this.titulo = titulo;
        this.isbn = isbn;
        this.anoPublicacao = anoPublicacao;
        this.paginas = paginas;
        this.autor = autor;
    }

    public void atualizar(String titulo, String isbn, Integer anoPublicacao, Integer paginas, Autor autor) {
        this.titulo = titulo;
        this.isbn = isbn;
        this.anoPublicacao = anoPublicacao;
        this.paginas = paginas;
        this.autor = autor;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getIsbn() { return isbn; }
    public Integer getAnoPublicacao() { return anoPublicacao; }
    public Integer getPaginas() { return paginas; }
    public Autor getAutor() { return autor; }
}
