package com.chicao.livraria.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// @RestControllerAdvice = @ControllerAdvice + @ResponseBody.
// É um "interceptador global de exceções": quando QUALQUER controller lança uma exceção que
// ninguém tratou, o DispatcherServlet procura aqui um método @ExceptionHandler compatível
// com o tipo da exceção. O valor retornado é convertido em JSON (por causa do @ResponseBody).
// Resultado: nenhum try/catch espalhado nos controllers e um formato de erro padronizado.
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // @ExceptionHandler(Tipo.class): "se estourar esta exceção (ou uma subclasse), execute este método".
    // Quando mais de um método serve, o Spring escolhe o tipo MAIS ESPECÍFICO.
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> naoEncontrado(RecursoNaoEncontradoException ex, HttpServletRequest req) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage(), req);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<ErroResponse> regraDeNegocio(RegraDeNegocioException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage(), req);
    }

    // Lançada pelo Spring quando o @Valid encontra campos inválidos no @RequestBody.
    // Montamos um mapa campo -> mensagem para o front-end exibir embaixo de cada input.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            // putIfAbsent: se um campo falhar em duas regras, fica a primeira mensagem.
            campos.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        ErroResponse corpo = new ErroResponse(LocalDateTime.now(), 400, "Bad Request",
                "Um ou mais campos são inválidos", req.getRequestURI(), campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    // JSON malformado (vírgula sobrando) ou tipo errado ("paginas": "abc") no corpo da requisição.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> jsonInvalido(HttpMessageNotReadableException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou JSON inválido", req);
    }

    // Tipo errado na URL: GET /api/livros/abc (esperava Long).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tipoInvalido(MethodArgumentTypeMismatchException ex, HttpServletRequest req) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Valor inválido para o parâmetro '" + ex.getName() + "': " + ex.getValue(), req);
    }

    // Última barreira: o banco recusou (UNIQUE/FK) algo que escapou da checagem do service,
    // por exemplo duas requisições simultâneas com o mesmo ISBN.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> integridade(DataIntegrityViolationException ex, HttpServletRequest req) {
        return resposta(HttpStatus.CONFLICT, "Operação viola uma restrição do banco de dados", req);
    }

    // Qualquer outra coisa: loga o erro completo no servidor, mas NÃO devolve o stack trace ao
    // cliente (vazaria detalhes internos, um problema de segurança).
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> generico(Exception ex, HttpServletRequest req) {
        log.error("Erro inesperado em {}", req.getRequestURI(), ex);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno inesperado", req);
    }

    private ResponseEntity<ErroResponse> resposta(HttpStatus status, String mensagem, HttpServletRequest req) {
        ErroResponse corpo = ErroResponse.de(status.value(), status.getReasonPhrase(), mensagem, req.getRequestURI());
        return ResponseEntity.status(status).body(corpo);
    }
}
