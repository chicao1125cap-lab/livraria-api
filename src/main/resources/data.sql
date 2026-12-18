-- Dados de exemplo carregados a cada inicialização (o banco é em memória).
-- Os IDs não são informados: o banco gera (IDENTITY), então serão 1, 2, 3...
INSERT INTO autores (nome, email) VALUES ('Machado de Assis', 'machado@livraria.com');
INSERT INTO autores (nome, email) VALUES ('Clarice Lispector', 'clarice@livraria.com');

INSERT INTO livros (titulo, isbn, ano_publicacao, paginas, autor_id)
VALUES ('Dom Casmurro', '978-8535910663', 1899, 256, 1);
INSERT INTO livros (titulo, isbn, ano_publicacao, paginas, autor_id)
VALUES ('Memórias Póstumas de Brás Cubas', '978-8535910670', 1881, 368, 1);
INSERT INTO livros (titulo, isbn, ano_publicacao, paginas, autor_id)
VALUES ('A Hora da Estrela', '978-8532505016', 1977, 88, 2);
