# Livraria API: CRUD de Livros e Autores (Spring Boot 3 + Java 17)

[![ci](https://github.com/chicao1125cap-lab/livraria-api/actions/workflows/ci.yml/badge.svg)](https://github.com/chicao1125cap-lab/livraria-api/actions/workflows/ci.yml)

Projeto de estudos: uma API REST em camadas com Spring Boot 3.5, JPA/Hibernate, Bean Validation e banco H2 em memória.
O código tem comentários linha a linha explicando cada anotação.

## 1. Como rodar

Pré-requisitos: JDK 17 ou superior e Maven 3.9 ou superior (ou abra a pasta no IntelliJ, que baixa tudo sozinho).

```bash
mvn spring-boot:run        # sobe em http://localhost:8080
mvn test                   # roda os 8 testes de integração (MockMvc)
```

Ao subir, o `data.sql` cria 2 autores (ids 1 e 2) e 3 livros. Os dados somem quando a aplicação para.

**Console do H2:** http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:livraria`
- User: `sa`
- Password: (vazio)

## 2. Estrutura e fluxo de uma requisição

```
src/main/java/com/chicao/livraria
├── LivrariaApiApplication.java   @SpringBootApplication (ponto de partida)
├── config/CorsConfig.java        @Configuration + @Bean (libera o front em 4200/5173/3000)
├── controller/                   @RestController: traduz HTTP <-> service
├── dto/                          records de entrada (Request, com validação) e saída (Response)
├── exception/                    exceções de negócio + @RestControllerAdvice
├── model/                        @Entity Autor (1) <-> (N) Livro
├── repository/                   JpaRepository + Query Methods + uma @Query JPQL
└── service/                      regras de negócio + @Transactional
```

```
Cliente --JSON--> Controller --(@Valid ok)--> Service --> Repository --> H2
                     │                          │
                     │ @Valid falhou            │ lançou exceção
                     └──────────> GlobalExceptionHandler ──> JSON de erro padronizado
```

1. O `DispatcherServlet` recebe o HTTP e escolhe o método pelo `@GetMapping`/`@PostMapping`.
2. O Jackson converte o corpo em record (`@RequestBody`) e o `@Valid` valida.
3. O controller chama o service. O proxy do `@Transactional` abre a transação.
4. O service aplica as regras, usa o repository e converte a entidade em DTO **dentro** da transação.
5. A transação faz commit. O DTO vira JSON na resposta.
6. Se algo der errado em qualquer passo, o `GlobalExceptionHandler` monta a resposta de erro.

## 3. Endpoints

| Método | Rota | Sucesso | Erros possíveis |
|---|---|---|---|
| GET | `/api/autores` | 200 | |
| GET | `/api/autores/{id}` | 200 | 404, 400 (id não numérico) |
| POST | `/api/autores` | 201 + `Location` | 400 (validação), 409 (e-mail repetido) |
| PUT | `/api/autores/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/autores/{id}` | 204 | 404, 409 (autor tem livros) |
| GET | `/api/livros` | 200 | |
| GET | `/api/livros?titulo=casmurro` | 200 | |
| GET | `/api/livros?autorId=1` | 200 | 404 (autor não existe) |
| GET | `/api/livros/{id}` | 200 | 404, 400 |
| POST | `/api/livros` | 201 + `Location` | 400, 404 (autorId), 409 (ISBN repetido) |
| PUT | `/api/livros/{id}` | 200 | 400, 404, 409 |
| DELETE | `/api/livros/{id}` | 204 | 404 |

## 4. Payloads de exemplo

### Criar autor: `POST /api/autores`
```json
{
  "nome": "Jorge Amado",
  "email": "jorge.amado@livraria.com"
}
```
Resposta `201 Created`:
```json
{ "id": 3, "nome": "Jorge Amado", "email": "jorge.amado@livraria.com", "quantidadeLivros": 0 }
```

### Atualizar autor: `PUT /api/autores/3`
```json
{
  "nome": "Jorge Amado de Faria",
  "email": "jorge@livraria.com"
}
```

### Criar livro: `POST /api/livros`
```json
{
  "titulo": "Capitães da Areia",
  "isbn": "978-8535914061",
  "anoPublicacao": 1937,
  "paginas": 280,
  "autorId": 3
}
```
Resposta `201 Created`:
```json
{
  "id": 4,
  "titulo": "Capitães da Areia",
  "isbn": "978-8535914061",
  "anoPublicacao": 1937,
  "paginas": 280,
  "autorId": 3,
  "autorNome": "Jorge Amado"
}
```

### Atualizar livro: `PUT /api/livros/4`
```json
{
  "titulo": "Capitães da Areia (edição comemorativa)",
  "isbn": "978-8535914061",
  "anoPublicacao": 1937,
  "paginas": 304,
  "autorId": 3
}
```

### Payload INVÁLIDO, para ver o `@Valid` funcionando: `POST /api/livros`
```json
{
  "titulo": "",
  "isbn": "abc",
  "paginas": -10
}
```
Resposta `400 Bad Request`:
```json
{
  "timestamp": "2026-12-05T14:30:00.123",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos são inválidos",
  "caminho": "/api/livros",
  "campos": {
    "titulo": "O título é obrigatório",
    "isbn": "ISBN deve ter de 10 a 17 caracteres, só dígitos e hífens",
    "anoPublicacao": "O ano de publicação é obrigatório",
    "paginas": "O número de páginas deve ser maior que zero",
    "autorId": "O autorId é obrigatório"
  }
}
```
(A ordem dos campos pode variar.)

### E-mail inválido: `POST /api/autores`
```json
{ "nome": "Fulano", "email": "isso-nao-e-email" }
```

### Outros erros para testar
- `GET /api/livros/999`: 404, "Livro com id 999 não encontrado"
- `GET /api/livros/abc`: 400, valor inválido para o parâmetro 'id'
- `DELETE /api/autores/1`: 409, o autor possui livros
- `POST /api/livros` com `"isbn": "978-8535910663"`: 409, ISBN já existe (Dom Casmurro)

## 5. Testando com curl

```bash
curl http://localhost:8080/api/livros
curl "http://localhost:8080/api/livros?titulo=hora"
curl -i -X POST http://localhost:8080/api/autores \
     -H "Content-Type: application/json" \
     -d '{"nome":"Jorge Amado","email":"jorge.amado@livraria.com"}'
curl -i -X DELETE http://localhost:8080/api/livros/3
```

No Windows (PowerShell), use `curl.exe` e aspas duplas escapadas, ou prefira Postman/Insomnia/Bruno.

## 6. Onde olhar quando der erro

- **Console da aplicação:** com `spring.jpa.show-sql=true`, cada SQL gerado aparece formatado. Assim dá para ver o `JOIN FETCH` e o `UPDATE` saindo sozinho no commit (dirty checking).
- **`LazyInitializationException`:** você acessou `livro.getAutor().getNome()` fora de uma transação. Converta para DTO dentro do service.
- **`Table "AUTORES" not found` no data.sql:** falta `spring.jpa.defer-datasource-initialization=true`.
- **Erro de CORS no navegador:** a origem do front não está na lista do `CorsConfig`.
- **409 inesperado:** veja a mensagem. Pode ser um e-mail ou ISBN repetido, ou um autor com livros.

## 7. Próximos passos de estudo (e por quê)

1. **Paginação com `Pageable`.** `findAll()` sem limite não escala. O Spring Data já entrega `Page<T>` pronto.
2. **PostgreSQL + Flyway.** `ddl-auto=create-drop` não serve para produção. Migrations versionam o esquema.
3. **Testes unitários do service com Mockito.** Testam as regras sem subir o Spring, e por isso rodam rápido.
4. **springdoc-openapi (Swagger UI).** Documentação interativa dos endpoints, gerada a partir das anotações.
5. **Spring Security + JWT.** Hoje qualquer um pode apagar livros.
6. **Front-end em React ou Angular consumindo esta API.** O CORS já está pronto para as portas padrão.
