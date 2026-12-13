package umc.devapp.assistencia.api;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import umc.devapp.assistencia.aplicacao.ClienteService;
import umc.devapp.assistencia.aplicacao.OrcamentoService;
import umc.devapp.assistencia.comando.FabricaDeComandos;
import umc.devapp.assistencia.comando.Servicos;

/** Nos testes de controller, a fábrica real cria os comandos reais sobre serviços simulados (@MockBean). */
@TestConfiguration
public class ConfiguracaoDeTeste {

    @Bean
    public FabricaDeComandos fabricaDeComandos(OrcamentoService orcamentos, ClienteService clientes) {
        return new FabricaDeComandos(new Servicos(orcamentos, clientes));
    }
}
