package org.example

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.core.env.Environment
import spock.lang.Specification

/**
 * @author Guilherme Lima Conte
 */
@SpringBootTest
class TodoListApplicationSpec extends Specification {
    @Autowired
    Environment ambiente

    def "a aplicação sobe na porta 8081, com o banco em memória"() {
        expect: "a configuração principal somada à dos testes"
        ambiente.getProperty('server.port') == '8081'
        ambiente.getProperty('spring.datasource.url').startsWith('jdbc:h2:mem')
    }
}
