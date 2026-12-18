package com.chicao.livraria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// @SpringBootApplication junta 3 anotações em uma:
//  1) @SpringBootConfiguration -> esta classe também é uma classe de configuração (@Configuration).
//  2) @EnableAutoConfiguration -> o Spring olha o classpath (o que está no pom.xml) e configura
//     sozinho o que encontrar: achou H2 + JPA? Cria DataSource, EntityManager e TransactionManager.
//     Achou spring-web? Sobe um Tomcat embutido na porta 8080.
//  3) @ComponentScan -> varre ESTE pacote (com.chicao.livraria) e todos os subpacotes procurando
//     classes anotadas (@RestController, @Service, @Repository, @Configuration...) e as registra
//     como "beans" no contêiner. Por isso esta classe fica na raiz: tudo abaixo dela é encontrado.
@SpringBootApplication
public class LivrariaApiApplication {

    public static void main(String[] args) {
        // Cria o ApplicationContext (o "contêiner" que guarda e liga todos os beans),
        // executa as autoconfigurações e inicia o servidor web.
        SpringApplication.run(LivrariaApiApplication.class, args);
    }
}
