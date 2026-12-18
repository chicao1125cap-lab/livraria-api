package com.chicao.livraria.service;

import com.chicao.livraria.dto.AutorRequest;
import com.chicao.livraria.dto.AutorResponse;
import com.chicao.livraria.exception.RecursoNaoEncontradoException;
import com.chicao.livraria.exception.RegraDeNegocioException;
import com.chicao.livraria.model.Autor;
import com.chicao.livraria.repository.AutorRepository;
import com.chicao.livraria.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// @Service: especialização de @Component para a camada de REGRAS DE NEGÓCIO. Funcionalmente
// registra um bean singleton; semanticamente diz "aqui moram as regras, não HTTP nem SQL".
@Service
// @Transactional na CLASSE vale para todos os métodos públicos. Como a maioria aqui é leitura,
// o padrão da classe é readOnly = true; os métodos que escrevem sobrescrevem com @Transactional.
// Por baixo dos panos: o Spring cria um PROXY em volta deste bean. Ao chamar um método, o proxy
// abre a transação (BEGIN), executa o método e faz COMMIT; se sair RuntimeException, ROLLBACK.
// ATENÇÃO: chamar um método @Transactional de DENTRO da mesma classe (this.metodo()) não passa
// pelo proxy, então a anotação desse método interno é ignorada.
@Transactional(readOnly = true)
public class AutorService {

    // "final" + construtor = injeção de dependência pelo construtor.
    // Vantagens sobre @Autowired no atributo: dependências obrigatórias e imutáveis, fáceis de
    // ver, e a classe pode ser testada com "new AutorService(mockRepo, mockRepo)" sem Spring.
    private final AutorRepository autorRepository;
    private final LivroRepository livroRepository;

    // Com UM único construtor, o Spring injeta automaticamente; @Autowired é desnecessário.
    public AutorService(AutorRepository autorRepository, LivroRepository livroRepository) {
        this.autorRepository = autorRepository;
        this.livroRepository = livroRepository;
    }

    // readOnly = true (herdado da classe): avisa o Hibernate que nada será alterado. Ele pula o
    // "dirty checking" (comparar cada entidade com sua cópia original no fim da transação) e
    // não faz flush, economizando memória e CPU. Alguns bancos/drivers também otimizam a leitura.
    public List<AutorResponse> listar() {
        return autorRepository.findAll().stream()
                .map(AutorResponse::de)
                .toList();
    }

    public AutorResponse buscarPorId(Long id) {
        return AutorResponse.de(buscarEntidade(id));
    }

    // Escrita: sobrescreve o readOnly da classe com uma transação normal (leitura e escrita).
    @Transactional
    public AutorResponse criar(AutorRequest dados) {
        // Checagem amigável antes do INSERT; a constraint UNIQUE do banco continua sendo a garantia final.
        if (autorRepository.existsByEmail(dados.email())) {
            throw new RegraDeNegocioException("Já existe um autor com o e-mail " + dados.email());
        }
        Autor salvo = autorRepository.save(new Autor(dados.nome(), dados.email()));
        return AutorResponse.de(salvo);
    }

    @Transactional
    public AutorResponse atualizar(Long id, AutorRequest dados) {
        Autor autor = buscarEntidade(id);
        if (autorRepository.existsByEmailAndIdNot(dados.email(), id)) {
            throw new RegraDeNegocioException("Já existe outro autor com o e-mail " + dados.email());
        }
        // Repare: não chamamos save(). O objeto veio do banco, então está GERENCIADO pelo
        // Hibernate. No COMMIT, o dirty checking percebe que nome/email mudaram e gera o UPDATE.
        autor.atualizar(dados.nome(), dados.email());
        return AutorResponse.de(autor);
    }

    @Transactional
    public void excluir(Long id) {
        Autor autor = buscarEntidade(id);
        // Regra de negócio: não apagar autor com livros (a FK do banco também impediria,
        // mas com um erro genérico; aqui damos uma mensagem clara).
        if (livroRepository.existsByAutorId(id)) {
            throw new RegraDeNegocioException("Não é possível excluir: o autor possui livros cadastrados");
        }
        autorRepository.delete(autor);
    }

    // Reaproveitado pelo LivroService para ligar um livro ao seu autor.
    // Roda dentro da transação de quem chamou (propagação padrão REQUIRED).
    public Autor buscarEntidade(Long id) {
        return autorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Autor com id " + id + " não encontrado"));
    }
}
